package kr.ac.kumoh.s20230857.w26w14backend.domain.game.repository

import kr.ac.kumoh.s20230857.w26w14backend.game.entity.Game
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

interface SpringDataGameRepository : JpaRepository<Game, UUID> {
    fun findByIdAndUserId(id: UUID, userId: UUID): Game?
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<Game>
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Long
}

@Repository
class JpaGameRepository(
    private val jpaRepository: SpringDataGameRepository
) : GameRepository {

    override fun save(game: Game): Game =
        jpaRepository.save(game)

    override fun findByIdAndUserId(id: UUID, userId: UUID): Game? =
        jpaRepository.findByIdAndUserId(id, userId)

    override fun findAllByUserId(userId: UUID): List<Game> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    override fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean =
        jpaRepository.deleteByIdAndUserId(id, userId) > 0
}