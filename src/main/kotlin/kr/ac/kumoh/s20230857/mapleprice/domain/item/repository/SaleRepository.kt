// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Sale
import java.time.OffsetDateTime
import java.util.*

interface SaleRepository {
    /** 기간 안의 모든 체결 (목록 화면 시세용) */
    fun findBetween(from: OffsetDateTime, to: OffsetDateTime): List<Sale>
    /** 여러 아이템의 기간 안 체결 (관심 아이템·추천 매물 시세용) */
    fun findByItemIdsBetween(itemIds: Collection<UUID>, from: OffsetDateTime, to: OffsetDateTime): List<Sale>
    /** 한 아이템의 기간 안 체결 */
    fun findByItemBetween(itemId: UUID, from: OffsetDateTime, to: OffsetDateTime): List<Sale>
    /** 한 아이템의 최근 체결 10건 (to 이전) */
    fun findRecentByItem(itemId: UUID, to: OffsetDateTime): List<Sale>
}
