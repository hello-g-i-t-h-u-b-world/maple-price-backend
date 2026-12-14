package kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import kr.ac.kumoh.s20230857.w26w14backend.game.entity.Game
import java.time.OffsetDateTime
import java.util.*

@Schema(description = "게임 생성 요청")
data class CreateGameRequest(
    @field:NotBlank(message = "게임 이름은 필수입니다.")
    @field:Schema(description = "게임 이름", example = "오버워치")
    val name: String,

    @field:NotBlank(message = "장르는 필수입니다.")
    @field:Schema(description = "장르", example = "FPS")
    val genre: String,

    @field:NotBlank(message = "이미지는 필수입니다.")
    @field:Schema(description = "이미지", example = "https://example.com/images/overwatch.jpg")
    val image: String,

    @field:Schema(description = "간단한 설명", example = "개성 있는 영웅들을 선택해 싸우는 하이퍼 FPS 게임")
    val description: String?
) {
    fun toEntity(userId: UUID) = Game(
        userId = userId,
        name = name,
        genre = genre,
        image = image,
        description = description
    )
}

@Schema(description = "게임 수정 요청")
data class UpdateGameRequest(
    @field:NotBlank(message = "게임 이름은 필수입니다.")
    @field:Schema(example = "롤")
    val name: String,

    @field:NotBlank(message = "장르는 필수입니다.")
    @field:Schema(example = "MOBA")
    val genre: String,

    @field:NotBlank(message = "이미지는 필수입니다.")
    @field:Schema(description = "이미지", example = "https://example.com/images/lol.jpg")
    val image: String,

    @field:Schema(description = "간단한 설명", example = "5대5 팀 기반 전략 대전 게임")
    val description: String?
)

@Schema(description = "게임 응답")
data class GameResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val userId: UUID,
    val name: String,
    val genre: String,
    val image: String,
    val description: String?
) {
    companion object {
        fun from(game: Game) = GameResponse(
            id = game.id,
            createdAt = game.createdAt,
            userId = game.userId,
            name = game.name,
            genre = game.genre,
            image = game.image,
            description = game.description
        )
    }
}
