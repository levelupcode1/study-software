# 4단계: Repository 패턴 및 데이터베이스 연동

## 🎯 학습 목표

이 단계에서는 Repository 패턴을 이해하고, Spring Data JPA를 사용하여 데이터 접근 계층을 구현하는 방법을 학습합니다. 다양한 쿼리 방법과 트랜잭션 관리에 대해서도 다룹니다.

## 📚 학습 내용

### 1. Repository 패턴
- Repository 패턴의 개념과 장점
- Spring Data JPA의 기본 기능
- JpaRepository 인터페이스 활용
- 커스텀 Repository 구현

### 2. 쿼리 작성 방법
- 메서드 이름 기반 쿼리 생성
- @Query 어노테이션을 사용한 JPQL
- @Query 어노테이션을 사용한 네이티브 쿼리
- @Modifying 어노테이션과 벌크 연산

### 3. 데이터베이스 연동
- H2 데이터베이스 설정 (개발용)
- MySQL 데이터베이스 설정 (운영용)
- 데이터베이스 마이그레이션
- 연결 풀 설정

### 4. 트랜잭션 관리
- @Transactional 어노테이션
- 트랜잭션 전파 속성
- 읽기 전용 트랜잭션
- 트랜잭션 격리 수준

## 🛠️ 실습 예제

### 예제 1: 기본 Repository 인터페이스
```kotlin
@Repository
interface UserRepository : JpaRepository<User, Long> {
    
    // 메서드 이름 기반 쿼리
    fun findByName(name: String): List<User>
    fun findByEmail(email: String): User?
    fun findByAgeGreaterThan(age: Int): List<User>
    fun findByNameContainingIgnoreCase(name: String): List<User>
    
    // 복합 조건 쿼리
    fun findByNameAndAge(name: String, age: Int): List<User>
    fun findByAgeBetween(minAge: Int, maxAge: Int): List<User>
    fun findByNameOrEmail(name: String, email: String): List<User>
    
    // 정렬과 페이징
    fun findByNameOrderByAgeDesc(name: String): List<User>
    fun findTop10ByOrderByCreatedAtDesc(): List<User>
}
```

### 예제 2: @Query를 사용한 JPQL
```kotlin
@Repository
interface PostRepository : JpaRepository<Post, Long> {
    
    @Query("SELECT p FROM Post p WHERE p.author.name = :authorName")
    fun findByAuthorName(@Param("authorName") authorName: String): List<Post>
    
    @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
    fun searchByKeyword(@Param("keyword") keyword: String): List<Post>
    
    @Query("SELECT p FROM Post p JOIN p.categories c WHERE c.name = :categoryName")
    fun findByCategoryName(@Param("categoryName") categoryName: String): List<Post>
    
    @Query("SELECT COUNT(p) FROM Post p WHERE p.author.id = :authorId")
    fun countByAuthorId(@Param("authorId") authorId: Long): Long
}
```

### 예제 3: 네이티브 쿼리
```kotlin
@Repository
interface CommentRepository : JpaRepository<Comment, Long> {
    
    @Query(
        value = "SELECT * FROM comments WHERE post_id = :postId ORDER BY created_at DESC",
        nativeQuery = true
    )
    fun findCommentsByPostIdOrderByCreatedAtDesc(@Param("postId") postId: Long): List<Comment>
    
    @Query(
        value = "SELECT c.*, u.name as author_name FROM comments c JOIN users u ON c.author_id = u.id WHERE c.post_id = :postId",
        nativeQuery = true
    )
    fun findCommentsWithAuthorByPostId(@Param("postId") postId: Long): List<Map<String, Any>>
}
```

### 예제 4: 벌크 연산
```kotlin
@Repository
interface UserRepository : JpaRepository<User, Long> {
    
    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.age < :age")
    fun updateStatusByAge(@Param("status") status: UserStatus, @Param("age") age: Int): Int
    
    @Modifying
    @Query("DELETE FROM User u WHERE u.status = :status")
    fun deleteByStatus(@Param("status") status: UserStatus): Int
}
```

### 예제 5: 커스텀 Repository 구현
```kotlin
// 커스텀 Repository 인터페이스
interface UserRepositoryCustom {
    fun findActiveUsersWithPosts(): List<User>
    fun getUserStatistics(): Map<String, Any>
}

// 커스텀 Repository 구현체
@Repository
class UserRepositoryImpl(
    private val entityManager: EntityManager
) : UserRepositoryCustom {
    
    override fun findActiveUsersWithPosts(): List<User> {
        val query = entityManager.createQuery(
            "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.posts WHERE u.status = :status",
            User::class.java
        )
        query.setParameter("status", UserStatus.ACTIVE)
        return query.resultList
    }
    
    override fun getUserStatistics(): Map<String, Any> {
        val query = entityManager.createQuery(
            "SELECT COUNT(u), AVG(u.age), MAX(u.age), MIN(u.age) FROM User u"
        )
        val result = query.singleResult as Array<Any>
        
        return mapOf(
            "totalUsers" to result[0],
            "averageAge" to result[1],
            "maxAge" to result[2],
            "minAge" to result[3]
        )
    }
}
```

## 🚀 실습 프로젝트: 블로그 시스템 Repository 구현

### 1. 프로젝트 구조
```
step-04-repository/
├── src/main/kotlin/com/example/repository/
│   ├── RepositoryApplication.kt
│   ├── entity/ (3단계에서 정의한 엔티티들)
│   ├── repository/
│   │   ├── UserRepository.kt
│   │   ├── PostRepository.kt
│   │   ├── CommentRepository.kt
│   │   ├── CategoryRepository.kt
│   │   └── UserProfileRepository.kt
│   └── service/
│       └── DataInitializationService.kt
```

### 2. 데이터베이스 설정
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  
  h2:
    console:
      enabled: true
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.H2Dialect
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
```

### 3. 트랜잭션 관리 예제
```kotlin
@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository
) {
    
    @Transactional(readOnly = true)
    fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }
    
    fun createUserWithPost(userData: CreateUserRequest, postData: CreatePostRequest): User {
        // 사용자 생성
        val user = User(
            name = userData.name,
            email = userData.email,
            age = userData.age
        )
        val savedUser = userRepository.save(user)
        
        // 게시글 생성
        val post = Post(
            title = postData.title,
            content = postData.content,
            author = savedUser
        )
        postRepository.save(post)
        
        return savedUser
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun updateUserStatus(userId: Long, status: UserStatus) {
        val user = userRepository.findById(userId)
            .orElseThrow { EntityNotFoundException("User not found") }
        
        // 상태 업데이트 로직
        userRepository.updateStatusByAge(status, user.age)
    }
}
```

## 📝 과제

1. **기본 Repository 구현**
   - 모든 엔티티에 대한 Repository 인터페이스를 구현해보세요
   - 메서드 이름 기반 쿼리를 다양하게 작성해보세요

2. **고급 쿼리 작성**
   - @Query를 사용한 JPQL 쿼리를 작성해보세요
   - 네이티브 쿼리를 사용한 복잡한 조회를 구현해보세요

3. **트랜잭션 관리**
   - 다양한 트랜잭션 전파 속성을 사용해보세요
   - 읽기 전용 트랜잭션을 적절히 활용해보세요

## 🔍 학습 체크리스트

- [ ] Repository 패턴의 개념을 이해했는가?
- [ ] JpaRepository의 기본 메서드를 사용할 수 있는가?
- [ ] 메서드 이름 기반 쿼리를 작성할 수 있는가?
- [ ] @Query를 사용한 JPQL 쿼리를 작성할 수 있는가?
- [ ] 네이티브 쿼리를 사용할 수 있는가?
- [ ] @Transactional을 적절히 사용할 수 있는가?
- [ ] 커스텀 Repository를 구현할 수 있는가?

## 📖 추가 학습 자료

- [Spring Data JPA 공식 문서](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [JPA 쿼리 메서드 가이드](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#jpa.query-methods)

---

**다음 단계**: 5단계에서는 서비스 레이어와 비즈니스 로직을 다룹니다.
