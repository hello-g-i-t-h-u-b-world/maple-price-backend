package kr.ac.kumoh.s20230857.w26w14backend.domain.game.service

import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.CreateGameRequest
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.GameResponse
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.dto.UpdateGameRequest
import kr.ac.kumoh.s20230857.w26w14backend.domain.game.repository.GameRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class GameService(
    private val gameRepository: GameRepository
) {
    @Transactional
    fun createGame(userId: UUID, request: CreateGameRequest): GameResponse {
        val saved = gameRepository.save(request.toEntity(userId))
        return GameResponse.from(saved)
    }

    fun getGame(userId: UUID, id: UUID): GameResponse {
        val game = gameRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 ID의 곡을 찾을 수 없습니다: $id")
        return GameResponse.from(game)
    }

    fun getAllGames(userId: UUID): List<GameResponse> =
        gameRepository.findAllByUserId(userId).map(GameResponse::from)

    @Transactional
    fun updateGame(userId: UUID, id: UUID, request: UpdateGameRequest): GameResponse {
        val existing = gameRepository.findByIdAndUserId(id, userId)
            ?: throw NoSuchElementException("해당 ID의 곡을 찾을 수 없습니다: $id")

        existing.name = request.name
        existing.genre = request.genre
        existing.image = request.image
        existing.description = request.description

        return GameResponse.from(gameRepository.save(existing))
    }

    @Transactional
    fun deleteGame(userId: UUID, id: UUID) {
        if (!gameRepository.deleteByIdAndUserId(id, userId)) {
            throw NoSuchElementException("삭제할 곡을 찾을 수 없습니다: $id")
        }
    }
}
