// [새로 작성] CRUD 부분은 예제 GameService와 같은 흐름, 추천 매물(getDeals)은 새로 설계
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.service

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Listing
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.ItemRepository
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.ListingRepository
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.SaleRepository
import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.PriceCalculator
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.dto.*
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.entity.WatchItem
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.repository.WatchRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class WatchService(
    private val watchRepository: WatchRepository,
    private val itemRepository: ItemRepository,
    private val listingRepository: ListingRepository,
    private val saleRepository: SaleRepository,
) {
    // ───────────── UC4 관심 아이템 CRUD ─────────────

    /** 등록. 없는 아이템이면 404 */
    @Transactional
    fun create(userId: UUID, request: CreateWatchRequest): WatchResponse {
        findItem(request.itemId!!)
        val saved = watchRepository.save(request.toEntity(userId))
        return toResponses(listOf(saved), PriceCalculator.DEFAULT_DEAL_PCT).first()
    }

    /** 한 건 조회. 없거나 남의 것이면 404 */
    fun get(userId: UUID, id: UUID, dealPct: Int): WatchResponse =
        toResponses(listOf(findMine(userId, id)), dealPct).first()

    /** 내 관심 아이템 전체 (최근 등록순) */
    fun getAll(userId: UUID, dealPct: Int): List<WatchResponse> =
        toResponses(watchRepository.findAllByUserId(userId), dealPct)

    /** 수정. 바꾸려는 아이템이 없으면 404 */
    @Transactional
    fun update(userId: UUID, id: UUID, request: UpdateWatchRequest): WatchResponse {
        val existing = findMine(userId, id)
        findItem(request.itemId!!)

        existing.itemId = request.itemId
        existing.maxPrice = request.maxPrice
        existing.minStarforce = request.minStarforce
        existing.minOptionPct = request.minOptionPct
        existing.memo = request.memo.cleanMemo()

        return toResponses(listOf(watchRepository.save(existing)), PriceCalculator.DEFAULT_DEAL_PCT).first()
    }

    /** 삭제. 없거나 남의 것이면 404 */
    @Transactional
    fun delete(userId: UUID, id: UUID) {
        if (!watchRepository.deleteByIdAndUserId(id, userId)) {
            throw NoSuchElementException("삭제할 관심 아이템을 찾을 수 없습니다: $id")
        }
    }

    // ───────────── UC5 추천 매물 ─────────────

    /**
     * 내 관심 아이템마다 최신 매물을 조건으로 거르고, 목표가 이하이거나 시세보다 dealPct% 이상 싼 것만 모은다.
     * 정렬: 할인율 큰 순 (시세가 없어 할인율이 null이면 뒤로), 같으면 가격 낮은 순.
     */
    fun getDeals(userId: UUID, dealPct: Int): List<DealResponse> {
        val watches = watchRepository.findAllByUserId(userId)
        if (watches.isEmpty()) return emptyList()
        val items = itemRepository.findAllByIds(watches.map { it.itemId }.toSet()).associateBy { it.id }
        val market = loadMarket(items.keys)

        return watches.flatMap { watch ->
            val item = items[watch.itemId] ?: return@flatMap emptyList()
            evaluate(watch, market, dealPct)
                .filter { it.reasons.isNotEmpty() }
                .map { DealResponse.of(watch, item, it.listing, market.priceOf(watch.itemId), it.discountPct, it.reasons) }
        }.sortedWith(compareBy<DealResponse, Double?>(nullsLast(reverseOrder())) { it.discountPct }.thenBy { it.price })
    }

    // ───────────── 내부 도우미 ─────────────

    /** 기준일(최신 수집일)의 매물과 최근 30일 시세를 아이템별로 한 번에 모아 둔 것 */
    private class Market(
        val listingsByItem: Map<UUID, List<Listing>>,
        val marketPriceByItem: Map<UUID, Long?>,
    ) {
        fun priceOf(itemId: UUID): Long? = marketPriceByItem[itemId]
    }

    /** 판정 결과 한 줄 (매물 + 할인율 + 추천 이유) */
    private data class Evaluated(val listing: Listing, val discountPct: Double?, val reasons: List<String>)

    /** 여러 아이템의 매물·시세를 쿼리 3번(최신일, 매물, 체결)으로 불러온다 */
    private fun loadMarket(itemIds: Collection<UUID>): Market {
        val latestDate = listingRepository.latestDate() ?: return Market(emptyMap(), emptyMap())
        val listings = listingRepository.findByItemIdsAndDate(itemIds, latestDate).groupBy { it.itemId }
        val (from, to) = PriceCalculator.marketWindow(latestDate)
        val pricesByItem = saleRepository.findByItemIdsBetween(itemIds, from, to)
            .groupBy({ it.itemId }, { it.price })
        return Market(listings, itemIds.associateWith { PriceCalculator.median(pricesByItem[it].orEmpty()) })
    }

    /** 관심 아이템 하나에 대해 조건에 맞는 매물을 가격순으로 판정한다 */
    private fun evaluate(watch: WatchItem, market: Market, dealPct: Int): List<Evaluated> {
        val marketPrice = market.priceOf(watch.itemId)
        return market.listingsByItem[watch.itemId].orEmpty()
            .filter { WatchMatcher.meetsCondition(it.starforce, it.optionPct, watch.minStarforce, watch.minOptionPct) }
            .map { listing ->
                val discount = PriceCalculator.discountPct(listing.price, marketPrice)
                Evaluated(listing, discount, WatchMatcher.reasons(listing.price, discount, dealPct, watch.maxPrice))
            }
    }

    /** 관심 아이템 엔티티 → 응답 (아이템 정보·시세·조건 맞는 최저가·추천 수를 붙인다) */
    private fun toResponses(watches: List<WatchItem>, dealPct: Int): List<WatchResponse> {
        if (watches.isEmpty()) return emptyList()
        val items = itemRepository.findAllByIds(watches.map { it.itemId }.toSet()).associateBy { it.id }
        val market = loadMarket(items.keys)
        return watches.map { watch ->
            val item: Item = items[watch.itemId]
                ?: throw NoSuchElementException("아이템을 찾을 수 없습니다: ${watch.itemId}")
            val evaluated = evaluate(watch, market, dealPct)
            WatchResponse.of(
                watch = watch,
                item = item,
                marketPrice = market.priceOf(watch.itemId),
                lowestMatchingPrice = evaluated.minOfOrNull { it.listing.price },
                dealCount = evaluated.count { it.reasons.isNotEmpty() },
            )
        }
    }

    private fun findMine(userId: UUID, id: UUID): WatchItem =
        watchRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 ID의 관심 아이템을 찾을 수 없습니다: $id")

    private fun findItem(itemId: UUID): Item =
        itemRepository.findById(itemId) ?: throw NoSuchElementException("아이템을 찾을 수 없습니다: $itemId")
}
