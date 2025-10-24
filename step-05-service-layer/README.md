# 5단계: 서비스 레이어 및 비즈니스 로직

## 🎯 학습 목표

이 단계에서는 서비스 레이어의 역할과 비즈니스 로직을 분리하는 방법을 학습합니다. 의존성 주입, 트랜잭션 관리, 그리고 코틀린의 확장 함수를 활용한 서비스 구현을 다룹니다.

## 📚 학습 내용

### 1. 서비스 레이어 패턴
- 서비스 레이어의 역할과 책임
- 비즈니스 로직과 데이터 접근 로직의 분리
- 서비스 간의 의존성 관리
- 도메인 서비스와 애플리케이션 서비스

### 2. 의존성 주입
- @Service 어노테이션과 컴포넌트 스캔
- 생성자 주입과 필드 주입
- @Autowired와 @RequiredArgsConstructor
- 순환 의존성 문제 해결

### 3. 트랜잭션 관리
- @Transactional 어노테이션 활용
- 트랜잭션 전파 속성
- 읽기 전용 트랜잭션
- 트랜잭션 롤백 조건

### 4. 코틀린 확장 함수 활용
- 확장 함수를 통한 유틸리티 메서드
- DSL(Domain Specific Language) 구현
- 코틀린의 null 안전성 활용

## 🛠️ 실습 예제

### 예제 1: 기본 서비스 클래스
```kotlin
@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val userProfileRepository: UserProfileRepository
) {
    
    @Transactional(readOnly = true)
    fun getAllUsers(): List<User> {
        return userRepository.findAll()
    }
    
    @Transactional(readOnly = true)
    fun getUserById(id: Long): User {
        return userRepository.findById(id)
            .orElseThrow { EntityNotFoundException("User not found with id: $id") }
    }
    
    fun createUser(userData: CreateUserRequest): User {
        // 이메일 중복 검사
        if (userRepository.existsByEmail(userData.email)) {
            throw IllegalArgumentException("Email already exists: ${userData.email}")
        }
        
        val user = User(
            name = userData.name,
            email = userData.email,
            age = userData.age
        )
        
        return userRepository.save(user)
    }
    
    fun updateUser(id: Long, userData: UpdateUserRequest): User {
        val user = getUserById(id)
        
        val updatedUser = user.copy(
            name = userData.name ?: user.name,
            email = userData.email ?: user.email,
            age = userData.age ?: user.age
        )
        
        return userRepository.save(updatedUser)
    }
    
    fun deleteUser(id: Long) {
        val user = getUserById(id)
        userRepository.delete(user)
    }
}
```

### 예제 2: 복합 비즈니스 로직
```kotlin
@Service
@Transactional
class PostService(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val categoryRepository: CategoryRepository
) {
    
    fun createPostWithCategories(postData: CreatePostRequest, categoryIds: List<Long>): Post {
        val author = userRepository.findById(postData.authorId)
            .orElseThrow { EntityNotFoundException("Author not found") }
        
        val post = Post(
            title = postData.title,
            content = postData.content,
            author = author
        )
        
        // 카테고리 추가
        categoryIds.forEach { categoryId ->
            val category = categoryRepository.findById(categoryId)
                .orElseThrow { EntityNotFoundException("Category not found") }
            post.addCategory(category)
        }
        
        return postRepository.save(post)
    }
    
    fun getPostsWithStatistics(): List<PostWithStatistics> {
        return postRepository.findAll().map { post ->
            PostWithStatistics(
                post = post,
                commentCount = post.comments.size,
                categoryNames = post.categories.map { it.name }
            )
        }
    }
}
```

### 예제 3: 확장 함수 활용
```kotlin
// User 확장 함수
fun User.isActive(): Boolean = this.status == UserStatus.ACTIVE

fun User.getFullInfo(): String = """
    이름: $name
    이메일: $email
    나이: $age
    상태: $status
    게시글 수: ${posts.size}
    댓글 수: ${comments.size}
""".trimIndent()

// Post 확장 함수
fun Post.getSummary(maxLength: Int = 100): String {
    val summary = if (content.length > maxLength) {
        content.substring(0, maxLength) + "..."
    } else {
        content
    }
    return "제목: $title\n내용: $summary"
}

fun Post.isPopular(): Boolean = comments.size > 10

// 서비스에서 확장 함수 사용
@Service
class UserService {
    
    fun getActiveUsersWithInfo(): List<String> {
        return userRepository.findAll()
            .filter { it.isActive() }
            .map { it.getFullInfo() }
    }
}
```

### 예제 4: 트랜잭션 관리
```kotlin
@Service
@Transactional
class BlogService(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository
) {
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun createUserWithInitialPost(userData: CreateUserRequest, postData: CreatePostRequest): User {
        // 사용자 생성
        val user = User(
            name = userData.name,
            email = userData.email,
            age = userData.age
        )
        val savedUser = userRepository.save(user)
        
        // 초기 게시글 생성
        val post = Post(
            title = postData.title,
            content = postData.content,
            author = savedUser
        )
        postRepository.save(post)
        
        return savedUser
    }
    
    @Transactional(readOnly = true)
    fun getBlogStatistics(): BlogStatistics {
        val totalUsers = userRepository.count()
        val totalPosts = postRepository.count()
        val totalComments = commentRepository.count()
        
        return BlogStatistics(
            totalUsers = totalUsers,
            totalPosts = totalPosts,
            totalComments = totalComments,
            averagePostsPerUser = if (totalUsers > 0) totalPosts.toDouble() / totalUsers else 0.0
        )
    }
    
    @Transactional(rollbackFor = [Exception::class])
    fun transferPostToNewAuthor(postId: Long, newAuthorId: Long): Post {
        val post = postRepository.findById(postId)
            .orElseThrow { EntityNotFoundException("Post not found") }
        
        val newAuthor = userRepository.findById(newAuthorId)
            .orElseThrow { EntityNotFoundException("New author not found") }
        
        // 게시글 작성자 변경
        val updatedPost = post.copy(author = newAuthor)
        return postRepository.save(updatedPost)
    }
}
```

## 🚀 실습 프로젝트: 블로그 시스템 서비스 구현

### 1. 프로젝트 구조
```
step-05-service-layer/
├── src/main/kotlin/com/example/servicelayer/
│   ├── ServiceLayerApplication.kt
│   ├── service/
│   │   ├── UserService.kt
│   │   ├── PostService.kt
│   │   ├── CommentService.kt
│   │   ├── CategoryService.kt
│   │   └── BlogService.kt
│   ├── dto/
│   │   ├── CreateUserRequest.kt
│   │   ├── UpdateUserRequest.kt
│   │   └── BlogStatistics.kt
│   └── extensions/
│       ├── UserExtensions.kt
│       └── PostExtensions.kt
```

### 2. DTO 클래스
```kotlin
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

data class BlogStatistics(
    val totalUsers: Long,
    val totalPosts: Long,
    val totalComments: Long,
    val averagePostsPerUser: Double
)

data class PostWithStatistics(
    val post: Post,
    val commentCount: Int,
    val categoryNames: List<String>
)
```

## 📝 과제

1. **기본 서비스 구현**
   - 모든 엔티티에 대한 서비스 클래스를 구현해보세요
   - 적절한 트랜잭션 관리를 적용해보세요

2. **비즈니스 로직 구현**
   - 복합적인 비즈니스 로직을 구현해보세요
   - 예외 처리와 검증 로직을 추가해보세요

3. **확장 함수 활용**
   - 엔티티에 대한 유용한 확장 함수를 작성해보세요
   - DSL을 활용한 서비스 메서드를 구현해보세요

## 🔍 학습 체크리스트

- [ ] 서비스 레이어의 역할을 이해했는가?
- [ ] @Service와 @Transactional을 적절히 사용할 수 있는가?
- [ ] 의존성 주입을 올바르게 구현할 수 있는가?
- [ ] 트랜잭션 전파 속성을 이해하고 사용할 수 있는가?
- [ ] 코틀린의 확장 함수를 활용할 수 있는가?
- [ ] 비즈니스 로직을 적절히 분리할 수 있는가?

## 📖 추가 학습 자료

- [Spring Framework 공식 문서](https://docs.spring.io/spring-framework/docs/current/reference/html/)
- [Kotlin 확장 함수 가이드](https://kotlinlang.org/docs/extensions.html)

---

**다음 단계**: 6단계에서는 데이터 검증과 예외 처리를 다룹니다.
