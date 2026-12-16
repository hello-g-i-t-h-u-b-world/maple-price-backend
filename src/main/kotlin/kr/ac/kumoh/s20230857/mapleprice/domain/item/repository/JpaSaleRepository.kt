// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Sale
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.util.*

interface SpringDataSaleRepository : JpaRepository<Sale, UUID> {
    fun findBySoldAtGreaterThanEqualAndSoldAtLessThan(from: OffsetDateTime, to: OffsetDateTime): List<Sale>

    fun findByItemIdInAndSoldAtGreaterThanEqualAndSoldAtLessThan(
        itemIds: Collection<UUID>, from: OffsetDateTime, to: OffsetDateTime
    ): List<Sale>

    fun findByItemIdAndSoldAtGreaterThanEqualAndSoldAtLessThan(
        itemId: UUID, from: OffsetDateTime, to: OffsetDateTime
    ): List<Sale>

    fun findTop10ByItemIdAndSoldAtLessThanOrderBySoldAtDesc(itemId: UUID, to: OffsetDateTime): List<Sale>
}

@Repository
class JpaSaleRepository(
    private val jpaRepository: SpringDataSaleRepository
) : SaleRepository {

    override fun findBetween(from: OffsetDateTime, to: OffsetDateTime): List<Sale> =
        jpaRepository.findBySoldAtGreaterThanEqualAndSoldAtLessThan(from, to)

    override fun findByItemIdsBetween(itemIds: Collection<UUID>, from: OffsetDateTime, to: OffsetDateTime): List<Sale> =
        if (itemIds.isEmpty()) emptyList()
        else jpaRepository.findByItemIdInAndSoldAtGreaterThanEqualAndSoldAtLessThan(itemIds, from, to)

    override fun findByItemBetween(itemId: UUID, from: OffsetDateTime, to: OffsetDateTime): List<Sale> =
        jpaRepository.findByItemIdAndSoldAtGreaterThanEqualAndSoldAtLessThan(itemId, from, to)

    override fun findRecentByItem(itemId: UUID, to: OffsetDateTime): List<Sale> =
        jpaRepository.findTop10ByItemIdAndSoldAtLessThanOrderBySoldAtDesc(itemId, to)
}
