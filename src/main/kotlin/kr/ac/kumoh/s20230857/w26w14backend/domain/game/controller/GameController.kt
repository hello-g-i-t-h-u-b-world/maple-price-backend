package kr.ac.kumoh.s20230857.w26w14backend.domain.game.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.service.GameService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Games", description = "게임 관리 API")
@RestController
@RequestMapping("/api/v1/games")
class GameController(
    private val gameService: GameService
) {
    @Operation(summary = "게임 등록")
    @PostMapping
    fun createGame(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: CreateGameRequest
    ): ResponseEntity<GameResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.status(HttpStatus.CREATED).body(gameService.createGame(userId, request))
    }

    @Operation(summary = "게임 조회")
    @GetMapping("/{id}")
    fun getGame(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ): ResponseEntity<GameResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(gameService.getGame(userId, id))
    }

    @Operation(summary = "전체 조회")
    @GetMapping
    fun getAllGames(
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<List<GameResponse>> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(gameService.getAllGames(userId))
    }

    @Operation(summary = "게임 수정")
    @PutMapping("/{id}")
    fun updateGame(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateGameRequest
    ): ResponseEntity<GameResponse> {
        val userId = UUID.fromString(jwt.subject)
        return ResponseEntity.ok(gameService.updateGame(userId, id, request))
    }

    @Operation(summary = "게임 삭제")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteGame(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID
    ) {
        val userId = UUID.fromString(jwt.subject)
        gameService.deleteGame(userId, id)
    }
}