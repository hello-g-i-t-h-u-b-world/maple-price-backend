// [예제 그대로] 패키지 이름만 변경
package kr.ac.kumoh.s20230857.mapleprice.global.exception

import java.time.OffsetDateTime

data class ErrorResponse(
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val status: Int,
    val error: String,
    val message: String,
)
