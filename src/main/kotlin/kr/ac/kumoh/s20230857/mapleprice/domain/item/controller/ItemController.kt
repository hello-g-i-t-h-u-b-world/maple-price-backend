package kr.ac.kumoh.s20230857.mapleprice.domain.item.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import kr.ac.kumoh.s20230857.mapleprice.domain.item.dto.*
import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.ItemService
import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.PriceCalculator
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Items", description = "아이템·매물·시세 조회 API (로그인 불필요)")
@RestController
@RequestMapping("/api/v1/items")
class ItemController(
    private val itemService: ItemService
) {
    @Operation(summary = "아이템 목록 (최저가·시세 포함)")
    @GetMapping
    fun getItems(
        @Parameter(description = "상위 분류 또는 부위 (앞부분 일치)", example = "장신구")
        @RequestParam(required = false) category: String?,
        @Parameter(description = "이름 검색어 (부분 일치)", example = "링")
        @RequestParam(required = false) keyword: String?,
    ): ResponseEntity<List<ItemSummaryResponse>> =
        ResponseEntity.ok(itemService.getItems(category, keyword))

    @Operation(summary = "상위 분류 목록 (필터 버튼용)")
    @GetMapping("/categories")
    fun getCategories(): ResponseEntity<List<String>> =
        ResponseEntity.ok(itemService.getCategories())

    @Operation(summary = "아이템 상세 (시세·최저가·최근 체결)")
    @GetMapping("/{id}")
    fun getItem(@PathVariable id: UUID): ResponseEntity<ItemDetailResponse> =
        ResponseEntity.ok(itemService.getItem(id))

    @Operation(summary = "최신 수집일 매물 (가격순, 시세 대비 할인율 포함)")
    @GetMapping("/{id}/listings")
    fun getListings(
        @PathVariable id: UUID,
        @Parameter(description = "추천 기준 할인율 % (0~90)", example = "15")
        @RequestParam(defaultValue = "${PriceCalculator.DEFAULT_DEAL_PCT}") @Min(0) @Max(90) dealPct: Int,
    ): ResponseEntity<List<ListingResponse>> =
        ResponseEntity.ok(itemService.getListings(id, dealPct))

    @Operation(summary = "날짜별 최저가·매물 수")
    @GetMapping("/{id}/history")
    fun getHistory(@PathVariable id: UUID): ResponseEntity<List<HistoryPointResponse>> =
        ResponseEntity.ok(itemService.getHistory(id))
}
