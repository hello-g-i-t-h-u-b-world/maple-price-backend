// [예제 수정] 바꾼 곳: 패키지·클래스 이름 (W26w14BackendApplication → MaplePriceApplication)
package kr.ac.kumoh.s20230857.mapleprice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MaplePriceApplication

fun main(args: Array<String>) {
    runApplication<MaplePriceApplication>(*args)
}
