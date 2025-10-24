# 6단계: 데이터 검증 및 예외 처리

## 🎯 학습 목표

이 단계에서는 입력 데이터 검증과 예외 처리 메커니즘을 구현하는 방법을 학습합니다. Bean Validation, 글로벌 예외 처리, 그리고 표준화된 에러 응답을 다룹니다.

## 📚 학습 내용

### 1. Bean Validation
- @Valid, @NotNull, @Size 등 검증 어노테이션
- 커스텀 검증 어노테이션 작성
- 그룹 검증과 조건부 검증
- 코틀린과 Bean Validation 통합

### 2. 글로벌 예외 처리
- @ControllerAdvice를 활용한 글로벌 예외 처리
- @ExceptionHandler로 특정 예외 처리
- 예외 계층 구조 설계
- 에러 응답 표준화

### 3. 커스텀 예외 클래스
- 비즈니스 예외와 시스템 예외 구분
- 예외 체인과 원인 추적
- 로깅과 모니터링을 위한 예외 처리

### 4. 에러 응답 표준화
- 일관된 에러 응답 구조
- HTTP 상태 코드와 에러 코드 매핑
- 다국어 지원을 위한 메시지 처리

## 🛠️ 실습 예제

### 예제 1: Bean Validation
```kotlin
data class CreateUserRequest(
    @field:NotBlank(message = "이름은 필수입니다")
    @field:Size(min = 2, max = 50, message = "이름은 2-50자 사이여야 합니다")
    val name: String,
    
    @field:NotBlank(message = "이메일은 필수입니다")
    @field:Email(message = "올바른 이메일 형식이 아닙니다")
    val email: String,
    
    @field:Min(value = 1, message = "나이는 1 이상이어야 합니다")
    @field:Max(value = 150, message = "나이는 150 이하여야 합니다")
    val age: Int
)

data class UpdateUserRequest(
    @field:Size(min = 2, max = 50, message = "이름은 2-50자 사이여야 합니다")
    val name: String?,
    
    @field:Email(message = "올바른 이메일 형식이 아닙니다")
    val email: String?,
    
    @field:Min(value = 1, message = "나이는 1 이상이어야 합니다")
    @field:Max(value = 150, message = "나이는 150 이하여야 합니다")
    val age: Int?
)
```

### 예제 2: 커스텀 예외 클래스
```kotlin
// 비즈니스 예외
class BusinessException(
    message: String,
    val errorCode: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)

class UserNotFoundException(
    userId: Long
) : BusinessException(
    message = "사용자를 찾을 수 없습니다: $userId",
    errorCode = "USER_NOT_FOUND"
)

class EmailAlreadyExistsException(
    email: String
) : BusinessException(
    message = "이미 존재하는 이메일입니다: $email",
    errorCode = "EMAIL_ALREADY_EXISTS"
)

class PostNotFoundException(
    postId: Long
) : BusinessException(
    message = "게시글을 찾을 수 없습니다: $postId",
    errorCode = "POST_NOT_FOUND"
)
```

### 예제 3: 글로벌 예외 처리
```kotlin
@RestControllerAdvice
class GlobalExceptionHandler {
    
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    
    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(ex: BusinessException): ResponseEntity<ErrorResponse> {
        logger.warn("Business exception occurred: ${ex.message}", ex)
        
        val errorResponse = ErrorResponse(
            code = ex.errorCode,
            message = ex.message ?: "비즈니스 로직 오류가 발생했습니다",
            timestamp = LocalDateTime.now()
        )
        
        return ResponseEntity.badRequest().body(errorResponse)
    }
    
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        logger.warn("Validation exception occurred: ${ex.message}", ex)
        
        val errors = ex.bindingResult.fieldErrors.map { fieldError ->
            ValidationError(
                field = fieldError.field,
                message = fieldError.defaultMessage ?: "유효하지 않은 값입니다"
            )
        }
        
        val errorResponse = ErrorResponse(
            code = "VALIDATION_ERROR",
            message = "입력 데이터 검증에 실패했습니다",
            timestamp = LocalDateTime.now(),
            validationErrors = errors
        )
        
        return ResponseEntity.badRequest().body(errorResponse)
    }
    
    @ExceptionHandler(EntityNotFoundException::class)
    fun handleEntityNotFoundException(ex: EntityNotFoundException): ResponseEntity<ErrorResponse> {
        logger.warn("Entity not found: ${ex.message}", ex)
        
        val errorResponse = ErrorResponse(
            code = "ENTITY_NOT_FOUND",
            message = ex.message ?: "요청한 리소스를 찾을 수 없습니다",
            timestamp = LocalDateTime.now()
        )
        
        return ResponseEntity.notFound().build()
    }
    
    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unexpected error occurred: ${ex.message}", ex)
        
        val errorResponse = ErrorResponse(
            code = "INTERNAL_SERVER_ERROR",
            message = "서버 내부 오류가 발생했습니다",
            timestamp = LocalDateTime.now()
        )
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse)
    }
}
```

### 예제 4: 에러 응답 DTO
```kotlin
data class ErrorResponse(
    val code: String,
    val message: String,
    val timestamp: LocalDateTime,
    val validationErrors: List<ValidationError>? = null
)

data class ValidationError(
    val field: String,
    val message: String
)
```

### 예제 5: 서비스에서 예외 처리
```kotlin
@Service
@Transactional
class UserService(
    private val userRepository: UserRepository
) {
    
    fun createUser(userData: CreateUserRequest): User {
        // 이메일 중복 검사
        if (userRepository.existsByEmail(userData.email)) {
            throw EmailAlreadyExistsException(userData.email)
        }
        
        val user = User(
            name = userData.name,
            email = userData.email,
            age = userData.age
        )
        
        return userRepository.save(user)
    }
    
    fun getUserById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { UserNotFoundException(id) }
    }
    
    fun updateUser(id: Long, userData: UpdateUserRequest): User {
        val user = getUserById(id)
        
        // 이메일 변경 시 중복 검사
        if (userData.email != null && userData.email != user.email) {
            if (userRepository.existsByEmail(userData.email)) {
                throw EmailAlreadyExistsException(userData.email)
            }
        }
        
        val updatedUser = user.copy(
            name = userData.name ?: user.name,
            email = userData.email ?: user.email,
            age = userData.age ?: user.age
        )
        
        return userRepository.save(updatedUser)
    }
}
```

## 🚀 실습 프로젝트: 검증 및 예외 처리 시스템

### 1. 프로젝트 구조
```
step-06-validation/
├── src/main/kotlin/com/example/validation/
│   ├── ValidationApplication.kt
│   ├── exception/
│   │   ├── BusinessException.kt
│   │   ├── UserNotFoundException.kt
│   │   └── EmailAlreadyExistsException.kt
│   ├── dto/
│   │   ├── ErrorResponse.kt
│   │   └── ValidationError.kt
│   ├── handler/
│   │   └── GlobalExceptionHandler.kt
│   └── service/
│       └── UserService.kt
```

## 📝 과제

1. **검증 어노테이션 활용**
   - 다양한 Bean Validation 어노테이션을 사용해보세요
   - 커스텀 검증 어노테이션을 작성해보세요

2. **예외 처리 구현**
   - 비즈니스 예외와 시스템 예외를 구분해서 구현해보세요
   - 글로벌 예외 처리기를 완성해보세요

3. **에러 응답 표준화**
   - 일관된 에러 응답 구조를 설계해보세요
   - 다국어 지원을 위한 메시지 처리를 구현해보세요

## 🔍 학습 체크리스트

- [ ] Bean Validation 어노테이션을 사용할 수 있는가?
- [ ] 커스텀 검증 어노테이션을 작성할 수 있는가?
- [ ] @ControllerAdvice를 사용한 글로벌 예외 처리를 구현할 수 있는가?
- [ ] 비즈니스 예외와 시스템 예외를 구분할 수 있는가?
- [ ] 표준화된 에러 응답을 설계할 수 있는가?
- [ ] 적절한 HTTP 상태 코드를 사용할 수 있는가?

## 📖 추가 학습 자료

- [Bean Validation 공식 문서](https://beanvalidation.org/)
- [Spring Boot Validation 가이드](https://spring.io/guides/gs/validating-form-input/)

---

**다음 단계**: 7단계에서는 스프링 시큐리티와 인증/인가를 다룹니다.
