package com.example.kotlinbasics

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@SpringBootTest
class KotlinBasicsTest {

    @Test
    fun `코틀린 기본 문법 테스트`() {
        val kotlinBasics = KotlinBasics()
        
        // 함수 테스트
        assertEquals("안녕하세요, 홍길동님!", kotlinBasics.greet("홍길동"))
        assertEquals(15, kotlinBasics.add(10, 5))
        
        // 변수 테스트
        assertEquals("코틀린", kotlinBasics.name)
        assertEquals(25, kotlinBasics.age)
    }
    
    @Test
    fun `User data class 테스트`() {
        val user = User(1L, "김철수", "kim@example.com", 30)
        
        assertEquals(1L, user.id)
        assertEquals("김철수", user.name)
        assertEquals("kim@example.com", user.email)
        assertEquals(30, user.age)
        
        // introduce 함수 테스트
        val introduction = user.introduce()
        assert(introduction.contains("김철수"))
        assert(introduction.contains("30살"))
        assert(introduction.contains("kim@example.com"))
    }
    
    @Test
    fun `Person 클래스 테스트`() {
        val person = Person("이영희", 25)
        
        assertEquals("이영희", person.name)
        assertEquals(25, person.age)
        
        // 생일 테스트
        person.haveBirthday()
        assertEquals(26, person.age)
        
        // 소개 테스트
        val introduction = person.introduce()
        assert(introduction.contains("이영희"))
        assert(introduction.contains("26살"))
    }
    
    @Test
    fun `null 안전성 테스트`() {
        val kotlinBasics = KotlinBasics()
        
        // null 안전성 예제 실행 (예외가 발생하지 않아야 함)
        kotlinBasics.nullSafetyExample()
    }
    
    @Test
    fun `컬렉션 사용 테스트`() {
        val kotlinBasics = KotlinBasics()
        
        // 컬렉션 예제 실행 (예외가 발생하지 않아야 함)
        kotlinBasics.collectionExample()
    }
}
