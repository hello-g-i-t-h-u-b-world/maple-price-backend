// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate
import java.util.*

/** 그날 경매장에 올라와 있던 매물 (수집일 기준 스냅샷, 읽기 전용) */
@Entity
@Table(name = "listings")
class Listing(
    @Id
    val id: UUID,
    val itemId: UUID,
    val collectedDate: LocalDate,
    val price: Long,
    val starforce: Int,
    val potentialGrade: String?,
    val potential: String?,
    val additional: String?,
    val optionPct: Int,
)
