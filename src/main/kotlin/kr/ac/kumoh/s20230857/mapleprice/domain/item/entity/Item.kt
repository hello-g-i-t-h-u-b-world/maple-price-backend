// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.*

/** 경매장에서 거래되는 장비 한 종류 (아이콘 이미지 URL 포함) */
@Entity
@Table(name = "items")
class Item(
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    val name: String,
    val category: String,
    val image: String,
)
