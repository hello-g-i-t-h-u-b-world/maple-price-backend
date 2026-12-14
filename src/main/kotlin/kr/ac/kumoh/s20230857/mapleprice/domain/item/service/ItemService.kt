package kr.ac.kumoh.s20230857.mapleprice.domain.item.service

import kr.ac.kumoh.s20230857.mapleprice.domain.item.dto.*
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.ItemRepository
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.ListingRepository
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.SaleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class ItemService(
    private val itemRepository: ItemRepository,
    private val listingRepository: ListingRepository,
    private val saleRepository: SaleRepository,
) {
    /** 아이템 목록. category는 앞부분 일치("장신구"면 장신구 전체), keyword는 이름 부분 일치 */
    fun getItems(category: String?, keyword: String?): List<ItemSummaryResponse> {
        val items = itemRepository.findAll()
            .filter { category.isNullOrBlank() || it.category.startsWith(category.trim()) }
            .filter { keyword.isNullOrBlank() || it.name.contains(keyword.trim(), ignoreCase = true) }

        val latestDate = listingRepository.latestDate()
        val minPrices = latestDate?.let { date -> listingRepository.minPriceByItem(date).associateBy { it.itemId } }.orEmpty()
        val salesByItem = latestDate?.let { date ->
            val (from, to) = PriceCalculator.marketWindow(date)
            saleRepository.findBetween(from, to).groupBy { it.itemId }
        }.orEmpty()

        return items.map { item ->
            val prices = salesByItem[item.id].orEmpty().map { it.price }
            val min = minPrices[item.id]
            ItemSummaryResponse.of(
                item = item,
                lowestPrice = min?.minPrice,
                listingCount = min?.listingCount ?: 0,
                marketPrice = PriceCalculator.median(prices),
                saleCount = prices.size,
                latestDate = latestDate,
            )
        }
    }

    /** 필터 버튼용 상위 분류 (예: 방어구, 장신구, 어깨장식) */
    fun getCategories(): List<String> =
        itemRepository.findAll().map { it.category.substringBefore(" > ").trim() }.distinct().sorted()

    fun getItem(id: UUID): ItemDetailResponse {
        val item = findItem(id)
        val latestDate = listingRepository.latestDate()
        val listings = latestDate?.let { listingRepository.findByItemAndDate(id, it) }.orEmpty()
        val market = marketOf(id)
        val recent = latestDate?.let { saleRepository.findRecentByItem(id, PriceCalculator.marketWindow(it).second) }.orEmpty()

        return ItemDetailResponse(
            id = item.id,
            name = item.name,
            category = item.category,
            image = item.image,
            latestDate = latestDate,
            lowestPrice = listings.minOfOrNull { it.price },
            listingCount = listings.size.toLong(),
            marketPrice = market.price,
            saleCount = market.count,
            recentSales = recent.map(SaleResponse::from),
        )
    }

    /** 최신 수집일 매물 (가격순) + 시세 대비 할인율 */
    fun getListings(id: UUID, dealPct: Int): List<ListingResponse> {
        findItem(id)
        val latestDate = listingRepository.latestDate() ?: return emptyList()
        val market = marketOf(id).price
        return listingRepository.findByItemAndDate(id, latestDate).map { listing ->
            val discount = PriceCalculator.discountPct(listing.price, market)
            ListingResponse.of(listing, discount, PriceCalculator.isDeal(listing.price, discount, dealPct))
        }
    }

    fun getHistory(id: UUID): List<HistoryPointResponse> {
        findItem(id)
        return listingRepository.historyOf(id).map(HistoryPointResponse::from)
    }

    private data class Market(val price: Long?, val count: Int)

    /** 기준일(최신 수집일)까지 최근 30일 체결가 중앙값 */
    private fun marketOf(itemId: UUID): Market {
        val latestDate = listingRepository.latestDate() ?: return Market(null, 0)
        val (from, to) = PriceCalculator.marketWindow(latestDate)
        val prices = saleRepository.findByItemBetween(itemId, from, to).map { it.price }
        return Market(PriceCalculator.median(prices), prices.size)
    }

    private fun findItem(id: UUID): Item =
        itemRepository.findById(id) ?: throw NoSuchElementException("해당 ID의 아이템을 찾을 수 없습니다: $id")
}
