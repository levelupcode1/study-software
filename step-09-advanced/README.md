# 9단계: 고급 기능 (캐싱, 비동기 처리, 모니터링)

## 🎯 학습 목표

이 단계에서는 스프링 부트의 고급 기능들을 학습합니다. 캐싱, 비동기 처리, 모니터링, 그리고 성능 최적화 기법을 다룹니다.

## 📚 학습 내용

### 1. 캐싱 (Caching)
- 스프링 캐시 추상화
- @Cacheable, @CacheEvict, @CachePut
- Redis를 활용한 분산 캐시
- 캐시 전략과 TTL 설정

### 2. 비동기 처리
- @Async 어노테이션
- CompletableFuture 활용
- 비동기 메서드 예외 처리
- 스레드 풀 설정

### 3. 모니터링과 메트릭
- Spring Boot Actuator
- Micrometer와 Prometheus
- 헬스 체크와 메트릭 수집
- 로깅과 추적

### 4. 성능 최적화
- JPA 성능 최적화
- N+1 문제 해결
- 배치 처리와 벌크 연산
- 연결 풀 최적화

## 🛠️ 실습 예제

### 예제 1: 캐싱 구현
```kotlin
@Service
@Transactional
class UserService(
    private val userRepository: UserRepository
) {
    
    @Cacheable(value = ["users"], key = "#id")
    fun getUserById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { UserNotFoundException(id) }
    }
    
    @Cacheable(value = ["users"], key = "#email")
    fun getUserByEmail(email: String): User {
        return userRepository.findByEmail(email)
            ?: throw UserNotFoundException(email)
    }
    
    @CacheEvict(value = ["users"], key = "#user.id")
    fun updateUser(user: User): User {
        return userRepository.save(user)
    }
    
    @CacheEvict(value = ["users"], allEntries = true)
    fun clearUserCache() {
        // 캐시 전체 삭제
    }
    
    @Cacheable(value = ["userStats"], key = "'all'")
    fun getUserStatistics(): UserStatistics {
        val totalUsers = userRepository.count()
        val activeUsers = userRepository.countByStatus(UserStatus.ACTIVE)
        
        return UserStatistics(
            totalUsers = totalUsers,
            activeUsers = activeUsers,
            inactiveUsers = totalUsers - activeUsers
        )
    }
}
```

### 예제 2: 비동기 처리
```kotlin
@Service
class AsyncService {
    
    @Async("taskExecutor")
    fun processUserDataAsync(userId: Long): CompletableFuture<UserProcessResult> {
        return CompletableFuture.supplyAsync {
            // 시간이 오래 걸리는 작업 시뮬레이션
            Thread.sleep(2000)
            
            // 사용자 데이터 처리 로직
            val user = userRepository.findById(userId)
                .orElseThrow { UserNotFoundException(userId) }
            
            UserProcessResult(
                userId = userId,
                processedAt = LocalDateTime.now(),
                status = "COMPLETED"
            )
        }
    }
    
    @Async
    fun sendEmailAsync(email: String, subject: String, content: String): CompletableFuture<Void> {
        return CompletableFuture.runAsync {
            // 이메일 발송 로직
            Thread.sleep(1000)
            println("이메일 발송 완료: $email")
        }
    }
    
    @Async
    fun processMultipleUsersAsync(userIds: List<Long>): CompletableFuture<List<UserProcessResult>> {
        val futures = userIds.map { userId ->
            processUserDataAsync(userId)
        }
        
        return CompletableFuture.allOf(*futures.toTypedArray())
            .thenApply { futures.map { it.get() } }
    }
}

@Configuration
@EnableAsync
class AsyncConfig {
    
    @Bean("taskExecutor")
    fun taskExecutor(): TaskExecutor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 5
        executor.maxPoolSize = 10
        executor.queueCapacity = 100
        executor.setThreadNamePrefix("Async-")
        executor.initialize()
        return executor
    }
}
```

### 예제 3: 모니터링 설정
```kotlin
@Component
class CustomHealthIndicator : HealthIndicator {
    
    override fun health(): Health {
        return try {
            // 데이터베이스 연결 상태 확인
            val dbStatus = checkDatabaseConnection()
            
            // 외부 서비스 상태 확인
            val externalServiceStatus = checkExternalService()
            
            if (dbStatus && externalServiceStatus) {
                Health.up()
                    .withDetail("database", "UP")
                    .withDetail("external-service", "UP")
                    .build()
            } else {
                Health.down()
                    .withDetail("database", if (dbStatus) "UP" else "DOWN")
                    .withDetail("external-service", if (externalServiceStatus) "UP" else "DOWN")
                    .build()
            }
        } catch (e: Exception) {
            Health.down(e).build()
        }
    }
    
    private fun checkDatabaseConnection(): Boolean {
        // 데이터베이스 연결 확인 로직
        return true
    }
    
    private fun checkExternalService(): Boolean {
        // 외부 서비스 상태 확인 로직
        return true
    }
}

@Component
class CustomMetrics {
    
    private val userCounter = Counter.builder("users.created")
        .description("Number of users created")
        .register(Metrics.globalRegistry)
    
    private val userGauge = Gauge.builder("users.active")
        .description("Number of active users")
        .register(Metrics.globalRegistry) { getActiveUserCount() }
    
    private val userTimer = Timer.builder("users.processing.time")
        .description("Time taken to process user")
        .register(Metrics.globalRegistry)
    
    fun incrementUserCounter() {
        userCounter.increment()
    }
    
    fun recordUserProcessingTime(duration: Duration) {
        userTimer.record(duration)
    }
    
    private fun getActiveUserCount(): Double {
        // 활성 사용자 수 조회 로직
        return userRepository.countByStatus(UserStatus.ACTIVE).toDouble()
    }
}
```

### 예제 4: 성능 최적화
```kotlin
@Service
@Transactional
class OptimizedUserService(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository
) {
    
    @Transactional(readOnly = true)
    fun getUsersWithPosts(): List<UserWithPosts> {
        // N+1 문제 해결을 위한 JOIN FETCH 사용
        val users = userRepository.findAllWithPosts()
        
        return users.map { user ->
            UserWithPosts(
                user = user,
                postCount = user.posts.size,
                latestPost = user.posts.maxByOrNull { it.createdAt }
            )
        }
    }
    
    @Transactional(readOnly = true)
    fun getUsersWithPostsBatch(userIds: List<Long>): List<UserWithPosts> {
        // 배치 조회로 N+1 문제 해결
        val users = userRepository.findAllById(userIds)
        val posts = postRepository.findByAuthorIdIn(userIds)
        
        val postsByUserId = posts.groupBy { it.author.id }
        
        return users.map { user ->
            val userPosts = postsByUserId[user.id] ?: emptyList()
            UserWithPosts(
                user = user,
                postCount = userPosts.size,
                latestPost = userPosts.maxByOrNull { it.createdAt }
            )
        }
    }
    
    fun bulkUpdateUserStatus(userIds: List<Long>, status: UserStatus): Int {
        // 벌크 업데이트로 성능 최적화
        return userRepository.updateStatusByIds(userIds, status)
    }
    
    @Transactional(readOnly = true)
    fun getUsersWithPagination(pageable: Pageable): Page<User> {
        // 페이징을 통한 메모리 사용량 최적화
        return userRepository.findAll(pageable)
    }
}

// Repository에 최적화된 쿼리 추가
@Repository
interface UserRepository : JpaRepository<User, Long> {
    
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.posts")
    fun findAllWithPosts(): List<User>
    
    @Query("SELECT p FROM Post p WHERE p.author.id IN :userIds")
    fun findByAuthorIdIn(@Param("userIds") userIds: List<Long>): List<Post>
    
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.id IN :userIds")
    fun updateStatusByIds(@Param("userIds") userIds: List<Long>, @Param("status") status: UserStatus): Int
}
```

### 예제 5: 설정 파일
```yaml
# application.yml
spring:
  cache:
    type: redis
    redis:
      time-to-live: 600000 # 10분
      cache-null-values: false
  
  redis:
    host: localhost
    port: 6379
    timeout: 2000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
  
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true

logging:
  level:
    com.example.advanced: DEBUG
    org.springframework.cache: DEBUG
```

## 🚀 실습 프로젝트: 고급 기능 구현

### 1. 프로젝트 구조
```
step-09-advanced/
├── src/main/kotlin/com/example/advanced/
│   ├── AdvancedApplication.kt
│   ├── config/
│   │   ├── CacheConfig.kt
│   │   └── AsyncConfig.kt
│   ├── service/
│   │   ├── CachedUserService.kt
│   │   └── AsyncService.kt
│   ├── monitoring/
│   │   ├── CustomHealthIndicator.kt
│   │   └── CustomMetrics.kt
│   └── optimization/
│       └── OptimizedUserService.kt
```

## 📝 과제

1. **캐싱 구현**
   - Redis를 사용한 분산 캐시를 구현해보세요
   - 캐시 전략을 설계하고 적용해보세요

2. **비동기 처리**
   - 시간이 오래 걸리는 작업을 비동기로 처리해보세요
   - CompletableFuture를 활용한 복잡한 비동기 로직을 구현해보세요

3. **모니터링 설정**
   - Actuator를 활용한 헬스 체크를 구현해보세요
   - 커스텀 메트릭을 추가해보세요

4. **성능 최적화**
   - N+1 문제를 해결해보세요
   - 벌크 연산을 활용한 성능 최적화를 구현해보세요

## 🔍 학습 체크리스트

- [ ] 스프링 캐시를 설정하고 사용할 수 있는가?
- [ ] @Async를 사용한 비동기 처리를 구현할 수 있는가?
- [ ] Actuator를 활용한 모니터링을 설정할 수 있는가?
- [ ] 커스텀 헬스 체크와 메트릭을 구현할 수 있는가?
- [ ] JPA 성능 최적화 기법을 적용할 수 있는가?
- [ ] N+1 문제를 해결할 수 있는가?
- [ ] Redis를 활용한 분산 캐시를 구현할 수 있는가?

## 📖 추가 학습 자료

- [Spring Cache 공식 문서](https://docs.spring.io/spring-framework/docs/current/reference/html/integration.html#cache)
- [Spring Boot Actuator 가이드](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer 공식 문서](https://micrometer.io/docs)

---

**다음 단계**: 10단계에서는 배포와 운영을 다룹니다.
