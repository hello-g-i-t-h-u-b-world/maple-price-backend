// [새로 작성] 예제 Game 엔티티와 같은 모양 (연관관계 없이 userId·itemId를 UUID로 둔다)
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.*

/**
 * 관심 아이템: "이 아이템을 이 조건으로, 이 가격 이하로 사고 싶다".
 *
 * - [userId]는 Supabase Auth 사용자 id (JWT의 sub). 내 것만 보기는 서비스에서 userId 조건으로 지킨다.
 * - [maxPrice]가 null이면 목표가 없이 "시세보다 dealPct% 이상 싼 매물"만 추천한다.
 * - [minStarforce], [minOptionPct]는 매물을 거르는 최소 조건 (예: 18성 이상, 잠재 21% 이상).
 */
@Entity
@Table(name = "watch_items")
class WatchItem(
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    val userId: UUID,
    var itemId: UUID,
    var maxPrice: Long?,
    var minStarforce: Int,
    var minOptionPct: Int,

    @Column(columnDefinition = "TEXT")
    var memo: String?,
)
