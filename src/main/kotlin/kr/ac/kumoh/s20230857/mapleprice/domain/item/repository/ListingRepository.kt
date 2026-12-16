// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Listing
import java.time.LocalDate
import java.util.*

/** 아이템별 최저가·매물 수 (집계 결과) */
interface ItemMinPrice {
    val itemId: UUID
    val minPrice: Long
    val listingCount: Long
}

/** 날짜별 최저가·매물 수 (집계 결과) */
interface HistoryRow {
    val collectedDate: LocalDate
    val minPrice: Long
    val listingCount: Long
}

interface ListingRepository {
    /** 가장 최근 수집일. 매물이 하나도 없으면 null */
    fun latestDate(): LocalDate?
    fun findByItemAndDate(itemId: UUID, date: LocalDate): List<Listing>
    fun findByItemIdsAndDate(itemIds: Collection<UUID>, date: LocalDate): List<Listing>
    fun minPriceByItem(date: LocalDate): List<ItemMinPrice>
    fun historyOf(itemId: UUID): List<HistoryRow>
}
