// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import java.util.*

interface ItemRepository {
    fun findAll(): List<Item>
    fun findById(id: UUID): Item?
    fun findAllByIds(ids: Collection<UUID>): List<Item>
}
