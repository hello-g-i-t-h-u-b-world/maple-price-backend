// [새로 작성] 예제 GameRepository와 같은 메서드 구성
package kr.ac.kumoh.s20230857.mapleprice.domain.watch.repository

import kr.ac.kumoh.s20230857.mapleprice.domain.watch.entity.WatchItem
import java.util.*

/** 관심 아이템 저장소. 조회·삭제는 항상 userId를 함께 받아 남의 것에 손대지 못하게 한다. */
interface WatchRepository {
    fun save(watch: WatchItem): WatchItem
    fun findByIdAndUserId(id: UUID, userId: UUID): WatchItem?
    /** 내 관심 아이템 전체 (최근 등록순) */
    fun findAllByUserId(userId: UUID): List<WatchItem>
    /** 지웠으면 true, 없거나 남의 것이면 false */
    fun deleteByIdAndUserId(id: UUID, userId: UUID): Boolean
}
