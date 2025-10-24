package com.example.kotlinbasics

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDateTime

@RestController
class HelloController {
    
    @GetMapping("/hello")
    fun hello(): String {
        return "안녕하세요! 코틀린과 스프링 부트로 만든 첫 번째 애플리케이션입니다."
    }
    
    @GetMapping("/hello/{name}")
    fun helloWithName(@PathVariable name: String): String {
        return "안녕하세요, $name님! 코틀린의 문자열 템플릿을 사용했습니다."
    }
    
    @GetMapping("/time")
    fun currentTime(): String {
        val now = LocalDateTime.now()
        return "현재 시간: $now"
    }
}
