// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Listing
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.util.*

interface SpringDataListingRepository : JpaRepository<Listing, UUID> {
    @Query("select max(l.collectedDate) from Listing l")
    fun findLatestDate(): LocalDate?

    fun findByItemIdAndCollectedDateOrderByPriceAsc(itemId: UUID, collectedDate: LocalDate): List<Listing>

    fun findByItemIdInAndCollectedDateOrderByPriceAsc(itemIds: Collection<UUID>, collectedDate: LocalDate): List<Listing>

    @Query(
        """
        select l.itemId as itemId, min(l.price) as minPrice, count(l) as listingCount
        from Listing l
        where l.collectedDate = :date
        group by l.itemId
        """
    )
    fun minPriceByItem(date: LocalDate): List<ItemMinPrice>

    @Query(
        """
        select l.collectedDate as collectedDate, min(l.price) as minPrice, count(l) as listingCount
        from Listing l
        where l.itemId = :itemId
        group by l.collectedDate
        order by l.collectedDate
        """
    )
    fun historyOf(itemId: UUID): List<HistoryRow>
}

@Repository
class JpaListingRepository(
    private val jpaRepository: SpringDataListingRepository
) : ListingRepository {

    override fun latestDate(): LocalDate? =
        jpaRepository.findLatestDate()

    override fun findByItemAndDate(itemId: UUID, date: LocalDate): List<Listing> =
        jpaRepository.findByItemIdAndCollectedDateOrderByPriceAsc(itemId, date)

    override fun findByItemIdsAndDate(itemIds: Collection<UUID>, date: LocalDate): List<Listing> =
        if (itemIds.isEmpty()) emptyList()
        else jpaRepository.findByItemIdInAndCollectedDateOrderByPriceAsc(itemIds, date)

    override fun minPriceByItem(date: LocalDate): List<ItemMinPrice> =
        jpaRepository.minPriceByItem(date)

    override fun historyOf(itemId: UUID): List<HistoryRow> =
        jpaRepository.historyOf(itemId)
}
