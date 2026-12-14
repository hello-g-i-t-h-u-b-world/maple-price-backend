package kr.ac.kumoh.s20230857.w26w14backend.domain.game.repository

import kr.ac.kumoh.s20230857.w26w14backend.game.entity.Game
import java.util.*

interface GameRepository {
    fun save(game: Game): Game
    fun findByIdAndUserId(id: UUID, userId: UUID): Game?
    fun findAllByUserId(userId: UUID): List<Game>
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean
}
