// [새로 작성] 예제 GameDto와 같은 구성 (요청 DTO + toEntity, 응답 DTO + 변환 함수)
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Listing
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.entity.WatchItem
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "관심 아이템 등록 요청")
data class CreateWatchRequest(
    // UUID?로 받아야 빠졌을 때 JSON 파싱 오류가 아니라 "아이템은 필수입니다" 검증 메시지(400)가 나간다
    @field:NotNull(message = "아이템은 필수입니다.")
    @field:Schema(description = "아이템 id (GET /items의 id)")
    val itemId: UUID?,

    @field:PositiveOrZero(message = "목표가는 0 이상이어야 합니다.")
    @field:Schema(description = "목표가 (메소). 없으면 할인율로만 추천", example = "10000000000")
    val maxPrice: Long? = null,

    @field:Min(0, message = "최소 스타포스는 0 이상이어야 합니다.")
    @field:Max(30, message = "최소 스타포스는 30 이하여야 합니다.")
    @field:Schema(description = "최소 스타포스", example = "18")
    val minStarforce: Int = 0,

    @field:Min(0, message = "최소 잠재 %는 0 이상이어야 합니다.")
    @field:Max(100, message = "최소 잠재 %는 100 이하여야 합니다.")
    @field:Schema(description = "최소 핵심 잠재 %", example = "21")
    val minOptionPct: Int = 0,

    @field:Size(max = 200, message = "메모는 200자 이하여야 합니다.")
    @field:Schema(description = "메모", example = "본캐 펜던트")
    val memo: String? = null,
) {
    fun toEntity(userId: UUID) = WatchItem(
        userId = userId,
        itemId = itemId!!, // @Valid를 통과했으므로 null이 아니다
        maxPrice = maxPrice,
        minStarforce = minStarforce,
        minOptionPct = minOptionPct,
        memo = memo.cleanMemo(),
    )
}

@Schema(description = "관심 아이템 수정 요청 (등록과 같은 필드, 아이템도 바꿀 수 있다)")
data class UpdateWatchRequest(
    @field:NotNull(message = "아이템은 필수입니다.")
    val itemId: UUID?,

    @field:PositiveOrZero(message = "목표가는 0 이상이어야 합니다.")
    val maxPrice: Long? = null,

    @field:Min(0, message = "최소 스타포스는 0 이상이어야 합니다.")
    @field:Max(30, message = "최소 스타포스는 30 이하여야 합니다.")
    val minStarforce: Int = 0,

    @field:Min(0, message = "최소 잠재 %는 0 이상이어야 합니다.")
    @field:Max(100, message = "최소 잠재 %는 100 이하여야 합니다.")
    val minOptionPct: Int = 0,

    @field:Size(max = 200, message = "메모는 200자 이하여야 합니다.")
    val memo: String? = null,
)

/** 빈 메모("  ")는 null로 저장한다 */
fun String?.cleanMemo(): String? = this?.trim()?.ifBlank { null }

@Schema(description = "관심 아이템 (화면에 바로 쓰도록 아이템 정보와 추천 수를 붙인다)")
data class WatchResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val itemId: UUID,
    @field:Schema(example = "고통의 근원")
    val itemName: String,
    @field:Schema(description = "아이콘 이미지 URL")
    val itemImage: String,
    @field:Schema(example = "장신구 > 펜던트")
    val category: String,
    val maxPrice: Long?,
    val minStarforce: Int,
    val minOptionPct: Int,
    val memo: String?,
    @field:Schema(description = "시세: 최근 30일 체결가 중앙값. 체결이 없으면 null")
    val marketPrice: Long?,
    @field:Schema(description = "조건(성·잠재 %)에 맞는 최신 매물 중 최저가. 없으면 null")
    val lowestMatchingPrice: Long?,
    @field:Schema(description = "추천 매물 수 (조건에 맞고 목표가 이하이거나 시세보다 dealPct% 이상 쌈)")
    val dealCount: Int,
) {
    companion object {
        fun of(watch: WatchItem, item: Item, marketPrice: Long?, lowestMatchingPrice: Long?, dealCount: Int) =
            WatchResponse(
                id = watch.id,
                createdAt = watch.createdAt,
                itemId = item.id,
                itemName = item.name,
                itemImage = item.image,
                category = item.category,
                maxPrice = watch.maxPrice,
                minStarforce = watch.minStarforce,
                minOptionPct = watch.minOptionPct,
                memo = watch.memo,
                marketPrice = marketPrice,
                lowestMatchingPrice = lowestMatchingPrice,
                dealCount = dealCount,
            )
    }
}

@Schema(description = "추천 매물 (어느 관심 아이템 때문에 추천됐는지와 이유 포함)")
data class DealResponse(
    val watchId: UUID,
    val watchMemo: String?,
    val itemId: UUID,
    val itemName: String,
    val itemImage: String,
    @field:Schema(description = "매물 id")
    val listingId: UUID,
    val price: Long,
    val starforce: Int,
    val potentialGrade: String?,
    val potential: String?,
    val additional: String?,
    val optionPct: Int,
    val marketPrice: Long?,
    @field:Schema(description = "시세보다 몇 % 싼지 (비싸면 음수). 시세가 없으면 null", example = "26.4")
    val discountPct: Double?,
    @field:Schema(description = "추천 이유", example = "[\"목표가 이하\", \"시세보다 26.4% 쌈\"]")
    val reasons: List<String>,
) {
    companion object {
        fun of(watch: WatchItem, item: Item, listing: Listing, marketPrice: Long?, discountPct: Double?, reasons: List<String>) =
            DealResponse(
                watchId = watch.id,
                watchMemo = watch.memo,
                itemId = item.id,
                itemName = item.name,
                itemImage = item.image,
                listingId = listing.id,
                price = listing.price,
                starforce = listing.starforce,
                potentialGrade = listing.potentialGrade,
                potential = listing.potential,
                additional = listing.additional,
                optionPct = listing.optionPct,
                marketPrice = marketPrice,
                discountPct = discountPct,
                reasons = reasons,
            )
    }
}
