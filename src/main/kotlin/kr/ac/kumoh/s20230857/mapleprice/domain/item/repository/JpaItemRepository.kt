// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataItemRepository : JpaRepository<Item, UUID> {
    fun findAllByOrderByNameAsc(): List<Item>
}

@Repository
class JpaItemRepository(
    private val jpaRepository: SpringDataItemRepository
) : ItemRepository {

    override fun findAll(): List<Item> =
        jpaRepository.findAllByOrderByNameAsc()

    override fun findById(id: UUID): Item? =
        jpaRepository.findById(id).orElse(null)

    override fun findAllByIds(ids: Collection<UUID>): List<Item> =
        jpaRepository.findAllById(ids)
}
