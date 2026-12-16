// [새로 작성] 예제 GameController와 같은 구조 (JWT의 sub를 userId로 사용)
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.PriceCalculator
import kr.ac.kumoh.s20230857.mapleprice.domain.item.service.PriceCalculator.DEAL_PCT_MESSAGE
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.dto.*
import kr.ac.kumoh.s20230857.mapleprice.domain.watch.service.WatchService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Watches", description = "관심 아이템·추천 매물 API (로그인 필요, 내 것만)")
@RestController
@RequestMapping("/api/v1/watches")
class WatchController(
    private val watchService: WatchService
) {
    @Operation(summary = "관심 아이템 등록")
    @PostMapping
    fun create(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateWatchRequest,
    ): ResponseEntity<WatchResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.status(HttpStatus.CREATED).body(watchService.create(userId, request))
    }

    @Operation(summary = "내 관심 아이템 전체 (최근 등록순)")
    @GetMapping
    fun getAll(
        @AuthenticationPrincipal jwt: Jwt,
        @Parameter(description = "추천 수(dealCount)를 셀 할인율 기준 % (0~90)", example = "15")
        @RequestParam(defaultValue = "${PriceCalculator.DEFAULT_DEAL_PCT}") @Min(0, message = DEAL_PCT_MESSAGE) @Max(90, message = DEAL_PCT_MESSAGE) dealPct: Int,
    ): ResponseEntity<List<WatchResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(watchService.getAll(userId, dealPct))
    }

    @Operation(summary = "추천 매물 (내 관심 아이템 조건에 맞고, 목표가 이하이거나 시세보다 dealPct% 이상 싼 매물)")
    @GetMapping("/deals")
    fun getDeals(
        @AuthenticationPrincipal jwt: Jwt,
        @Parameter(description = "추천 기준 할인율 % (0~90)", example = "15")
        @RequestParam(defaultValue = "${PriceCalculator.DEFAULT_DEAL_PCT}") @Min(0, message = DEAL_PCT_MESSAGE) @Max(90, message = DEAL_PCT_MESSAGE) dealPct: Int,
    ): ResponseEntity<List<DealResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(watchService.getDeals(userId, dealPct))
    }

    @Operation(summary = "관심 아이템 한 건")
    @GetMapping("/{id}")
    fun get(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @RequestParam(defaultValue = "${PriceCalculator.DEFAULT_DEAL_PCT}") @Min(0, message = DEAL_PCT_MESSAGE) @Max(90, message = DEAL_PCT_MESSAGE) dealPct: Int,
    ): ResponseEntity<WatchResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(watchService.get(userId, id, dealPct))
    }

    @Operation(summary = "관심 아이템 수정")
    @PutMapping("/{id}")
    fun update(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateWatchRequest,
    ): ResponseEntity<WatchResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(watchService.update(userId, id, request))
    }

    @Operation(summary = "관심 아이템 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
    ) {
        val userId = UUID.fromString(jwt.subject)
        watchService.delete(userId, id)
    }
}
