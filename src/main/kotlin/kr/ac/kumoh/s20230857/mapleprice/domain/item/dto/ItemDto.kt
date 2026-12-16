// [새로 작성]
package kr.ac.kumoh.s20230857.mapleprice.domain.item.dto

import io.swagger.v3.oas.annotations.media.Schema
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Item
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Listing
import kr.ac.kumoh.s20230857.mapleprice.domain.item.entity.Sale
import kr.ac.kumoh.s20230857.mapleprice.domain.item.repository.HistoryRow
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "아이템 목록 한 줄 (최저가·시세 포함)")
data class ItemSummaryResponse(
    val id: UUID,
    @field:Schema(example = "고통의 근원")
    val name: String,
    @field:Schema(example = "장신구 > 펜던트")
    val category: String,
    @field:Schema(description = "아이콘 이미지 URL", example = "https://avatar.maplestory.nexon.com/ItemIcon/KEOAJDNB.png")
    val image: String,
    @field:Schema(description = "최신 수집일의 최저가 (메소). 매물이 없으면 null")
    val lowestPrice: Long?,
    @field:Schema(description = "최신 수집일의 매물 수")
    val listingCount: Long,
    @field:Schema(description = "시세: 최근 30일 체결가 중앙값 (메소). 체결이 없으면 null")
    val marketPrice: Long?,
    @field:Schema(description = "시세 계산에 쓴 체결 수")
    val saleCount: Int,
    @field:Schema(description = "기준일 (매물 최신 수집일)")
    val latestDate: LocalDate?,
) {
    companion object {
        fun of(item: Item, lowestPrice: Long?, listingCount: Long, marketPrice: Long?, saleCount: Int, latestDate: LocalDate?) =
            ItemSummaryResponse(
                id = item.id,
                name = item.name,
                category = item.category,
                image = item.image,
                lowestPrice = lowestPrice,
                listingCount = listingCount,
                marketPrice = marketPrice,
                saleCount = saleCount,
                latestDate = latestDate,
            )
    }
}

@Schema(description = "아이템 상세")
data class ItemDetailResponse(
    val id: UUID,
    val name: String,
    val category: String,
    val image: String,
    val latestDate: LocalDate?,
    val lowestPrice: Long?,
    val listingCount: Long,
    val marketPrice: Long?,
    val saleCount: Int,
    @field:Schema(description = "최근 체결 10건 (최신순)")
    val recentSales: List<SaleResponse>,
    @field:Schema(description = "날짜별 최저가·매물 수 (날짜순) — 가격 추이 막대용")
    val history: List<HistoryPointResponse>,
)

@Schema(description = "체결 기록")
data class SaleResponse(
    val soldAt: OffsetDateTime,
    val price: Long,
    val starforce: Int,
    val potentialGrade: String?,
    val potential: String?,
    val optionPct: Int,
) {
    companion object {
        fun from(sale: Sale) = SaleResponse(
            soldAt = sale.soldAt,
            price = sale.price,
            starforce = sale.starforce,
            potentialGrade = sale.potentialGrade,
            potential = sale.potential,
            optionPct = sale.optionPct,
        )
    }
}

@Schema(description = "매물 (시세 대비 할인율 포함)")
data class ListingResponse(
    val id: UUID,
    val price: Long,
    val starforce: Int,
    @field:Schema(example = "레전드리")
    val potentialGrade: String?,
    @field:Schema(example = "올스탯 +9% / 올스탯 +6% / STR +9%")
    val potential: String?,
    val additional: String?,
    @field:Schema(description = "핵심 잠재 % (주스탯 % 합 또는 공격력·마력 % 합 중 큰 값)", example = "24")
    val optionPct: Int,
    @field:Schema(description = "시세보다 몇 % 싼지 (비싸면 음수). 시세가 없으면 null", example = "12.9")
    val discountPct: Double?,
    @field:Schema(description = "할인율 기준 이상이면 true")
    val isDeal: Boolean,
) {
    companion object {
        fun of(listing: Listing, discountPct: Double?, isDeal: Boolean) = ListingResponse(
            id = listing.id,
            price = listing.price,
            starforce = listing.starforce,
            potentialGrade = listing.potentialGrade,
            potential = listing.potential,
            additional = listing.additional,
            optionPct = listing.optionPct,
            discountPct = discountPct,
            isDeal = isDeal,
        )
    }
}

@Schema(description = "날짜별 최저가")
data class HistoryPointResponse(
    val date: LocalDate,
    val minPrice: Long,
    val count: Long,
) {
    companion object {
        fun from(row: HistoryRow) = HistoryPointResponse(
            date = row.collectedDate,
            minPrice = row.minPrice,
            count = row.listingCount,
        )
    }
}
