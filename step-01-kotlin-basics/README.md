# 1단계: 코틀린 기초 문법 및 스프링 부트 프로젝트 설정

## 🎯 학습 목표

이 단계에서는 코틀린의 기본 문법을 익히고, 스프링 부트 프로젝트를 생성하여 간단한 Hello World 애플리케이션을 만들어봅니다.

## 📚 학습 내용

### 1. 코틀린 기본 문법
- 변수 선언 (val, var)
- 함수 정의
- 클래스와 객체
- null 안전성
- 컬렉션 사용법

### 2. 스프링 부트 프로젝트 설정
- Gradle 빌드 시스템
- 의존성 관리
- 애플리케이션 설정

## 🛠️ 실습 예제

### 예제 1: 코틀린 기본 문법
```kotlin
// 변수 선언
val name: String = "코틀린"  // 불변 변수
var age: Int = 25          // 가변 변수

// 함수 정의
fun greet(name: String): String {
    return "안녕하세요, $name님!"
}

// 간단한 함수
fun add(a: Int, b: Int) = a + b

// 클래스 정의
class Person(val name: String, var age: Int) {
    fun introduce(): String {
        return "저는 $name이고, ${age}살입니다."
    }
}
```

### 예제 2: null 안전성
```kotlin
// null 허용 변수
var nullableString: String? = null

// 안전한 호출
val length = nullableString?.length

// 엘비스 연산자
val safeLength = nullableString?.length ?: 0

// not-null 단언
val notNullLength = nullableString!!.length
```

### 예제 3: 컬렉션 사용
```kotlin
// 리스트
val numbers = listOf(1, 2, 3, 4, 5)
val doubled = numbers.map { it * 2 }

// 맵
val personMap = mapOf(
    "name" to "김철수",
    "age" to 30
)

// 필터링
val evenNumbers = numbers.filter { it % 2 == 0 }
```

## 🚀 실습 프로젝트: Hello World 애플리케이션

### 1. 프로젝트 생성
Spring Initializr를 사용하여 프로젝트를 생성하거나, 아래와 같이 수동으로 설정할 수 있습니다.

### 2. build.gradle.kts 설정
```kotlin
plugins {
    kotlin("jvm") version "1.9.21"
    kotlin("plugin.spring") version "1.9.21"
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.4"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
```

### 3. 메인 애플리케이션 클래스
```kotlin
@SpringBootApplication
class KotlinBasicsApplication

fun main(args: Array<String>) {
    runApplication<KotlinBasicsApplication>(*args)
}
```

### 4. 간단한 컨트롤러
```kotlin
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
}
```

## 📝 과제

1. **기본 문법 연습**
   - 사용자 정보를 담는 data class를 만들어보세요
   - 리스트에서 특정 조건에 맞는 요소를 찾는 함수를 작성해보세요

2. **애플리케이션 확장**
   - 현재 시간을 반환하는 엔드포인트를 추가해보세요
   - 사용자 정보를 JSON으로 반환하는 엔드포인트를 만들어보세요

## 🔍 학습 체크리스트

- [ ] 코틀린의 val과 var의 차이점을 이해했는가?
- [ ] 함수 정의 방법을 익혔는가?
- [ ] null 안전성 개념을 이해했는가?
- [ ] 스프링 부트 프로젝트를 생성할 수 있는가?
- [ ] 간단한 REST 엔드포인트를 만들 수 있는가?

## 📖 추가 학습 자료

- [Kotlin 공식 문서 - 기본 문법](https://kotlinlang.org/docs/basic-syntax.html)
- [Spring Boot 시작하기](https://spring.io/guides/gs/spring-boot/)

---

**다음 단계**: 2단계에서는 REST API의 기본 구조와 컨트롤러를 더 자세히 다룹니다.
