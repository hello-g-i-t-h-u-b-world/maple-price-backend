// [새로 작성] 예제 JpaGameRepository와 같은 3겹 구조 (인터페이스 + Spring Data + 구현)
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.watch.entity.WatchItem
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

/** Spring Data JPA가 메서드 이름을 보고 SQL을 만들어 준다 */
interface SpringDataWatchRepository : JpaRepository<WatchItem, UUID> {
    fun findByIdAndUserId(id: UUID, userId: UUID): WatchItem?
    fun findAllByUserIdOrderByCreatedAtDesc(userId: UUID): List<WatchItem>
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Long
}

@Repository
class JpaWatchRepository(
    private val jpaRepository: SpringDataWatchRepository
) : WatchRepository {

    override fun save(watch: WatchItem): WatchItem =
        jpaRepository.save(watch)

    override fun findByIdAndUserId(id: UUID, userId: UUID): WatchItem? =
        jpaRepository.findByIdAndUserId(id, userId)

    override fun findAllByUserId(userId: UUID): List<WatchItem> =
        jpaRepository.findAllByUserIdOrderByCreatedAtDesc(userId)

    override fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean =
        jpaRepository.deleteByIdAndUserId(id, userId) > 0
}
