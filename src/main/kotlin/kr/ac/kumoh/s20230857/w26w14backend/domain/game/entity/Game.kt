package kr.ac.kumoh.s20230857.w26w14backend.game.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.*

@Entity
@Table(name = "games")
class Game(
    @Id
    val id: UUID = UUID.randomUUID(),
    val createdAt: OffsetDateTime = OffsetDateTime.now(),
    val userId: UUID,
    var name: String,
    var genre: String,
    var image: String,

    @Column(columnDefinition = "TEXT")
    var description: String?
)