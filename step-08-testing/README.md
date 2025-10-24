# 8단계: 테스트 작성 (단위/통합 테스트)

## 🎯 학습 목표

이 단계에서는 테스트 주도 개발(TDD)과 품질 보증을 위한 테스트 작성 방법을 학습합니다. JUnit 5, MockK, 그리고 스프링 부트 테스트를 활용한 단위 테스트와 통합 테스트를 다룹니다.

## 📚 학습 내용

### 1. 테스트 기본 개념
- 단위 테스트 vs 통합 테스트
- 테스트 주도 개발(TDD) 방법론
- Given-When-Then 패턴
- 테스트 더블(Mock, Stub, Spy)

### 2. JUnit 5와 코틀린 테스트
- JUnit 5 기본 어노테이션
- AssertJ를 활용한 검증
- 파라미터화된 테스트
- 테스트 생명주기 관리

### 3. MockK를 활용한 모킹
- MockK 기본 사용법
- Mock 객체 생성과 설정
- 행위 검증(Verification)
- 스파이(Spy) 객체 활용

### 4. 스프링 부트 테스트
- @SpringBootTest 통합 테스트
- @WebMvcTest 컨트롤러 테스트
- @DataJpaTest Repository 테스트
- 테스트 데이터베이스 설정

## 🛠️ 실습 예제

### 예제 1: 단위 테스트 (Service)
```kotlin
@ExtendWith(MockKExtension::class)
class UserServiceTest {
    
    @MockK
    private lateinit var userRepository: UserRepository
    
    @InjectMockKs
    private lateinit var userService: UserService
    
    @Test
    fun `사용자 생성 성공`() {
        // Given
        val createRequest = CreateUserRequest(
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        val expectedUser = User(
            id = 1L,
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        
        every { userRepository.existsByEmail(any()) } returns false
        every { userRepository.save(any()) } returns expectedUser
        
        // When
        val result = userService.createUser(createRequest)
        
        // Then
        assertThat(result).isNotNull
        assertThat(result.name).isEqualTo("김철수")
        assertThat(result.email).isEqualTo("kim@example.com")
        assertThat(result.age).isEqualTo(30)
        
        verify { userRepository.existsByEmail("kim@example.com") }
        verify { userRepository.save(any()) }
    }
    
    @Test
    fun `이메일 중복 시 예외 발생`() {
        // Given
        val createRequest = CreateUserRequest(
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        
        every { userRepository.existsByEmail(any()) } returns true
        
        // When & Then
        assertThatThrownBy { userService.createUser(createRequest) }
            .isInstanceOf(EmailAlreadyExistsException::class.java)
            .hasMessage("이미 존재하는 이메일입니다: kim@example.com")
        
        verify { userRepository.existsByEmail("kim@example.com") }
        verify(exactly = 0) { userRepository.save(any()) }
    }
    
    @Test
    fun `사용자 조회 성공`() {
        // Given
        val userId = 1L
        val expectedUser = User(
            id = userId,
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        
        every { userRepository.findById(userId) } returns Optional.of(expectedUser)
        
        // When
        val result = userService.getUserById(userId)
        
        // Then
        assertThat(result).isEqualTo(expectedUser)
        verify { userRepository.findById(userId) }
    }
    
    @Test
    fun `존재하지 않는 사용자 조회 시 예외 발생`() {
        // Given
        val userId = 999L
        
        every { userRepository.findById(userId) } returns Optional.empty()
        
        // When & Then
        assertThatThrownBy { userService.getUserById(userId) }
            .isInstanceOf(UserNotFoundException::class.java)
            .hasMessage("사용자를 찾을 수 없습니다: $userId")
        
        verify { userRepository.findById(userId) }
    }
}
```

### 예제 2: 컨트롤러 테스트
```kotlin
@WebMvcTest(UserController::class)
class UserControllerTest {
    
    @Autowired
    private lateinit var mockMvc: MockMvc
    
    @MockkBean
    private lateinit var userService: UserService
    
    @Test
    fun `사용자 목록 조회 성공`() {
        // Given
        val users = listOf(
            User(1L, "김철수", "kim@example.com", 30),
            User(2L, "이영희", "lee@example.com", 25)
        )
        
        every { userService.getAllUsers() } returns users
        
        // When & Then
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].name", `is`("김철수")))
            .andExpect(jsonPath("$[1].name", `is`("이영희")))
        
        verify { userService.getAllUsers() }
    }
    
    @Test
    fun `사용자 생성 성공`() {
        // Given
        val createRequest = CreateUserRequest(
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        val createdUser = User(1L, "김철수", "kim@example.com", 30)
        
        every { userService.createUser(any()) } returns createdUser
        
        // When & Then
        mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.name", `is`("김철수")))
            .andExpect(jsonPath("$.email", `is`("kim@example.com")))
            .andExpect(jsonPath("$.age", `is`(30)))
        
        verify { userService.createUser(any()) }
    }
    
    @Test
    fun `잘못된 요청 데이터로 사용자 생성 실패`() {
        // Given
        val invalidRequest = CreateUserRequest(
            name = "", // 빈 이름
            email = "invalid-email", // 잘못된 이메일
            age = -1 // 음수 나이
        )
        
        // When & Then
        mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code", `is`("VALIDATION_ERROR")))
        
        verify(exactly = 0) { userService.createUser(any()) }
    }
}
```

### 예제 3: Repository 테스트
```kotlin
@DataJpaTest
class UserRepositoryTest {
    
    @Autowired
    private lateinit var userRepository: UserRepository
    
    @Autowired
    private lateinit var entityManager: TestEntityManager
    
    @Test
    fun `이메일로 사용자 조회 성공`() {
        // Given
        val user = User(
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        entityManager.persistAndFlush(user)
        
        // When
        val result = userRepository.findByEmail("kim@example.com")
        
        // Then
        assertThat(result).isNotNull
        assertThat(result?.name).isEqualTo("김철수")
        assertThat(result?.email).isEqualTo("kim@example.com")
    }
    
    @Test
    fun `나이 범위로 사용자 조회`() {
        // Given
        val user1 = User("김철수", "kim@example.com", 25)
        val user2 = User("이영희", "lee@example.com", 35)
        val user3 = User("박민수", "park@example.com", 45)
        
        entityManager.persistAndFlush(user1)
        entityManager.persistAndFlush(user2)
        entityManager.persistAndFlush(user3)
        
        // When
        val result = userRepository.findByAgeBetween(30, 40)
        
        // Then
        assertThat(result).hasSize(1)
        assertThat(result[0].name).isEqualTo("이영희")
    }
    
    @Test
    fun `이메일 존재 여부 확인`() {
        // Given
        val user = User("김철수", "kim@example.com", 30)
        entityManager.persistAndFlush(user)
        
        // When & Then
        assertThat(userRepository.existsByEmail("kim@example.com")).isTrue
        assertThat(userRepository.existsByEmail("nonexistent@example.com")).isFalse
    }
}
```

### 예제 4: 통합 테스트
```kotlin
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(locations = ["classpath:application-test.properties"])
class UserIntegrationTest {
    
    @Autowired
    private lateinit var testRestTemplate: TestRestTemplate
    
    @Autowired
    private lateinit var userRepository: UserRepository
    
    @AfterEach
    fun tearDown() {
        userRepository.deleteAll()
    }
    
    @Test
    fun `사용자 생성 및 조회 통합 테스트`() {
        // Given
        val createRequest = CreateUserRequest(
            name = "김철수",
            email = "kim@example.com",
            age = 30
        )
        
        // When - 사용자 생성
        val createResponse = testRestTemplate.postForEntity(
            "/api/users",
            createRequest,
            User::class.java
        )
        
        // Then - 생성 확인
        assertThat(createResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        assertThat(createResponse.body?.name).isEqualTo("김철수")
        
        val userId = createResponse.body?.id
        
        // When - 사용자 조회
        val getResponse = testRestTemplate.getForEntity(
            "/api/users/$userId",
            User::class.java
        )
        
        // Then - 조회 확인
        assertThat(getResponse.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponse.body?.name).isEqualTo("김철수")
        assertThat(getResponse.body?.email).isEqualTo("kim@example.com")
    }
    
    @Test
    fun `사용자 목록 조회 통합 테스트`() {
        // Given
        val user1 = User("김철수", "kim@example.com", 30)
        val user2 = User("이영희", "lee@example.com", 25)
        userRepository.saveAll(listOf(user1, user2))
        
        // When
        val response = testRestTemplate.getForEntity(
            "/api/users",
            Array<User>::class.java
        )
        
        // Then
        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).hasSize(2)
        assertThat(response.body?.map { it.name }).containsExactlyInAnyOrder("김철수", "이영희")
    }
}
```

## 🚀 실습 프로젝트: 테스트 코드 작성

### 1. 프로젝트 구조
```
step-08-testing/
├── src/test/kotlin/com/example/testing/
│   ├── unit/
│   │   ├── UserServiceTest.kt
│   │   └── PostServiceTest.kt
│   ├── integration/
│   │   ├── UserIntegrationTest.kt
│   │   └── PostIntegrationTest.kt
│   ├── controller/
│   │   ├── UserControllerTest.kt
│   │   └── PostControllerTest.kt
│   └── repository/
│       ├── UserRepositoryTest.kt
│       └── PostRepositoryTest.kt
```

### 2. 테스트 설정
```properties
# application-test.properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
logging.level.org.springframework.web=DEBUG
```

## 📝 과제

1. **단위 테스트 작성**
   - 모든 서비스 클래스에 대한 단위 테스트를 작성해보세요
   - MockK를 활용한 모킹을 구현해보세요

2. **통합 테스트 작성**
   - API 엔드포인트에 대한 통합 테스트를 작성해보세요
   - 데이터베이스 연동 테스트를 구현해보세요

3. **테스트 커버리지**
   - 테스트 커버리지를 측정하고 개선해보세요
   - 경계값 테스트와 예외 상황 테스트를 추가해보세요

## 🔍 학습 체크리스트

- [ ] JUnit 5의 기본 어노테이션을 사용할 수 있는가?
- [ ] MockK를 활용한 모킹을 구현할 수 있는가?
- [ ] 단위 테스트와 통합 테스트를 구분할 수 있는가?
- [ ] @SpringBootTest를 사용한 통합 테스트를 작성할 수 있는가?
- [ ] @WebMvcTest를 사용한 컨트롤러 테스트를 작성할 수 있는가?
- [ ] @DataJpaTest를 사용한 Repository 테스트를 작성할 수 있는가?
- [ ] Given-When-Then 패턴을 적용할 수 있는가?

## 📖 추가 학습 자료

- [JUnit 5 공식 문서](https://junit.org/junit5/docs/current/user-guide/)
- [MockK 공식 문서](https://mockk.io/)
- [Spring Boot Test 가이드](https://spring.io/guides/gs/testing-web/)

---

**다음 단계**: 9단계에서는 고급 기능을 다룹니다.
