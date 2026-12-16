// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.*

/** 실제로 팔린 체결 기록 (시세 계산용, 읽기 전용) */
@Entity
@Table(name = "sales")
class Sale(
    @Id
    val id: UUID,
    val itemId: UUID,
    val soldAt: OffsetDateTime,
    val price: Long,
    val starforce: Int,
    val potentialGrade: String?,
    val potential: String?,
    val optionPct: Int,
)
