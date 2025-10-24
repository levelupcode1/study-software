# 2단계: REST API 기본 구조 및 컨트롤러

## 🎯 학습 목표

이 단계에서는 RESTful API의 기본 구조를 이해하고, 스프링 부트의 컨트롤러를 사용하여 사용자 관리 API를 구현해봅니다.

## 📚 학습 내용

### 1. REST API 설계 원칙
- RESTful API의 6가지 제약 조건
- HTTP 메서드의 의미와 사용법
- 리소스 중심의 URL 설계
- 상태 코드의 적절한 사용

### 2. 스프링 부트 컨트롤러
- @RestController와 @Controller의 차이
- @RequestMapping과 HTTP 메서드별 어노테이션
- 요청 매핑과 파라미터 처리
- 응답 데이터 처리

### 3. 요청/응답 처리
- @PathVariable과 @RequestParam
- @RequestBody를 통한 JSON 데이터 처리
- ResponseEntity를 활용한 응답 제어
- HTTP 상태 코드 설정

## 🛠️ 실습 예제

### 예제 1: 기본 컨트롤러 구조
```kotlin
@RestController
@RequestMapping("/api/users")
class UserController {
    
    // GET /api/users
    @GetMapping
    fun getAllUsers(): List<User> {
        // 사용자 목록 반환
    }
    
    // GET /api/users/{id}
    @GetMapping("/{id}")
    fun getUserById(@PathVariable id: Long): User {
        // 특정 사용자 반환
    }
    
    // POST /api/users
    @PostMapping
    fun createUser(@RequestBody user: User): User {
        // 새 사용자 생성
    }
    
    // PUT /api/users/{id}
    @PutMapping("/{id}")
    fun updateUser(@PathVariable id: Long, @RequestBody user: User): User {
        // 사용자 정보 수정
    }
    
    // DELETE /api/users/{id}
    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        // 사용자 삭제
    }
}
```

### 예제 2: 요청 파라미터 처리
```kotlin
@RestController
class SearchController {
    
    // 쿼리 파라미터 처리
    @GetMapping("/search")
    fun searchUsers(
        @RequestParam name: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): List<User> {
        // 검색 로직
    }
    
    // 경로 변수와 쿼리 파라미터 조합
    @GetMapping("/users/{id}/posts")
    fun getUserPosts(
        @PathVariable id: Long,
        @RequestParam(required = false) category: String?
    ): List<Post> {
        // 사용자의 게시글 조회
    }
}
```

### 예제 3: 응답 제어
```kotlin
@RestController
class UserController {
    
    @PostMapping("/users")
    fun createUser(@RequestBody user: CreateUserRequest): ResponseEntity<User> {
        return try {
            val createdUser = userService.createUser(user)
            ResponseEntity.status(HttpStatus.CREATED).body(createdUser)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }
    
    @GetMapping("/users/{id}")
    fun getUserById(@PathVariable id: Long): ResponseEntity<User> {
        return userService.findById(id)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.notFound().build()
    }
}
```

## 🚀 실습 프로젝트: 사용자 관리 API

### 1. 프로젝트 구조
```
step-02-rest-controller/
├── src/main/kotlin/com/example/restcontroller/
│   ├── RestControllerApplication.kt
│   ├── controller/
│   │   ├── UserController.kt
│   │   └── PostController.kt
│   ├── dto/
│   │   ├── UserDto.kt
│   │   └── PostDto.kt
│   └── service/
│       ├── UserService.kt
│       └── PostService.kt
```

### 2. DTO 클래스 정의
```kotlin
// UserDto.kt
data class UserDto(
    val id: Long? = null,
    val name: String,
    val email: String,
    val age: Int
)

data class CreateUserRequest(
    val name: String,
    val email: String,
    val age: Int
)

data class UpdateUserRequest(
    val name: String?,
    val email: String?,
    val age: Int?
)
```

### 3. 서비스 클래스
```kotlin
@Service
class UserService {
    private val users = mutableListOf<UserDto>()
    private var nextId = 1L
    
    fun getAllUsers(): List<UserDto> = users.toList()
    
    fun getUserById(id: Long): UserDto? = users.find { it.id == id }
    
    fun createUser(request: CreateUserRequest): UserDto {
        val user = UserDto(
            id = nextId++,
            name = request.name,
            email = request.email,
            age = request.age
        )
        users.add(user)
        return user
    }
    
    fun updateUser(id: Long, request: UpdateUserRequest): UserDto? {
        val index = users.indexOfFirst { it.id == id }
        if (index == -1) return null
        
        val existingUser = users[index]
        val updatedUser = existingUser.copy(
            name = request.name ?: existingUser.name,
            email = request.email ?: existingUser.email,
            age = request.age ?: existingUser.age
        )
        users[index] = updatedUser
        return updatedUser
    }
    
    fun deleteUser(id: Long): Boolean {
        return users.removeIf { it.id == id }
    }
}
```

## 📝 과제

1. **기본 CRUD API 구현**
   - 사용자 생성, 조회, 수정, 삭제 API를 완성해보세요
   - 적절한 HTTP 상태 코드를 사용해보세요

2. **고급 기능 추가**
   - 사용자 검색 API (이름, 이메일로 검색)
   - 페이징 기능 추가
   - 사용자별 게시글 조회 API

3. **에러 처리**
   - 존재하지 않는 사용자 조회 시 404 응답
   - 잘못된 요청 데이터 시 400 응답

## 🔍 학습 체크리스트

- [ ] REST API의 기본 원칙을 이해했는가?
- [ ] @RestController와 @Controller의 차이를 알 수 있는가?
- [ ] HTTP 메서드별 어노테이션을 사용할 수 있는가?
- [ ] @PathVariable과 @RequestParam을 구분해서 사용할 수 있는가?
- [ ] @RequestBody로 JSON 데이터를 처리할 수 있는가?
- [ ] ResponseEntity로 응답을 제어할 수 있는가?

## 📖 추가 학습 자료

- [REST API 설계 가이드](https://restfulapi.net/)
- [Spring Web MVC 문서](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html)

---

**다음 단계**: 3단계에서는 데이터 모델링과 JPA 엔티티를 다룹니다.
