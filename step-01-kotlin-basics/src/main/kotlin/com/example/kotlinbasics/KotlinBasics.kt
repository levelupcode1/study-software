package com.example.kotlinbasics

/**
 * 코틀린 기본 문법 예제 클래스
 */
class KotlinBasics {
    
    // 1. 변수 선언
    val name: String = "코틀린"  // 불변 변수
    var age: Int = 25          // 가변 변수
    
    // 2. 함수 정의
    fun greet(name: String): String {
        return "안녕하세요, $name님!"
    }
    
    // 간단한 함수 (표현식 함수)
    fun add(a: Int, b: Int) = a + b
    
    // 3. null 안전성 예제
    fun nullSafetyExample() {
        var nullableString: String? = null
        
        // 안전한 호출
        val length = nullableString?.length
        
        // 엘비스 연산자
        val safeLength = nullableString?.length ?: 0
        
        println("문자열 길이: $safeLength")
    }
    
    // 4. 컬렉션 사용 예제
    fun collectionExample() {
        // 리스트
        val numbers = listOf(1, 2, 3, 4, 5)
        val doubled = numbers.map { it * 2 }
        
        // 필터링
        val evenNumbers = numbers.filter { it % 2 == 0 }
        
        println("원본: $numbers")
        println("2배: $doubled")
        println("짝수: $evenNumbers")
    }
}

/**
 * 사용자 정보를 담는 data class
 */
data class User(
    val id: Long,
    val name: String,
    val email: String,
    var age: Int
) {
    fun introduce(): String {
        return "저는 $name이고, ${age}살입니다. 이메일은 $email입니다."
    }
}

/**
 * Person 클래스 예제
 */
class Person(val name: String, var age: Int) {
    fun introduce(): String {
        return "저는 $name이고, ${age}살입니다."
    }
    
    fun haveBirthday() {
        age++
    }
}
