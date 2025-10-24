# 3단계: 데이터 모델링 및 JPA 엔티티

## 🎯 학습 목표

이 단계에서는 데이터 모델링의 기본 개념을 이해하고, JPA를 사용하여 엔티티를 정의하는 방법을 학습합니다. 사용자와 게시글 엔티티를 중심으로 관계형 데이터베이스의 관계를 모델링해봅니다.

## 📚 학습 내용

### 1. 데이터 모델링 기초
- 엔티티와 속성의 개념
- 관계형 데이터베이스의 관계 (1:1, 1:N, N:M)
- 정규화와 비정규화
- 코틀린 data class의 활용

### 2. JPA 엔티티 작성
- @Entity와 @Table 어노테이션
- @Id와 @GeneratedValue를 통한 기본키 설정
- @Column을 통한 컬럼 매핑
- @Enumerated를 통한 열거형 매핑

### 3. 엔티티 관계 설정
- @OneToMany와 @ManyToOne
- @ManyToMany 관계 설정
- @JoinColumn과 @JoinTable
- 연관관계의 주인과 mappedBy

### 4. 코틀린과 JPA
- 코틀린 data class와 JPA 엔티티
- null 안전성과 JPA
- 코틀린의 확장 함수 활용

## 🛠️ 실습 예제

### 예제 1: 기본 엔티티 정의
```kotlin
@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "name", nullable = false, length = 100)
    val name: String,
    
    @Column(name = "email", nullable = false, unique = true, length = 255)
    val email: String,
    
    @Column(name = "age")
    val age: Int,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    val status: UserStatus = UserStatus.ACTIVE,
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null
)

enum class UserStatus {
    ACTIVE, INACTIVE, SUSPENDED
}
```

### 예제 2: 1:N 관계 설정
```kotlin
@Entity
@Table(name = "posts")
data class Post(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "title", nullable = false, length = 200)
    val title: String,
    
    @Column(name = "content", columnDefinition = "TEXT")
    val content: String,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    val author: User,
    
    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null
)
```

### 예제 3: N:M 관계 설정
```kotlin
@Entity
@Table(name = "categories")
data class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "name", nullable = false, unique = true, length = 100)
    val name: String,
    
    @Column(name = "description", length = 500)
    val description: String? = null,
    
    @ManyToMany(mappedBy = "categories")
    val posts: MutableList<Post> = mutableListOf()
)

// Post 엔티티에 추가
@ManyToMany
@JoinTable(
    name = "post_categories",
    joinColumns = [JoinColumn(name = "post_id")],
    inverseJoinColumns = [JoinColumn(name = "category_id")]
)
val categories: MutableList<Category> = mutableListOf()
```

### 예제 4: 복합 키와 임베디드 타입
```kotlin
@Embeddable
data class Address(
    @Column(name = "street", length = 200)
    val street: String,
    
    @Column(name = "city", length = 100)
    val city: String,
    
    @Column(name = "zip_code", length = 20)
    val zipCode: String,
    
    @Column(name = "country", length = 100)
    val country: String
)

@Entity
@Table(name = "user_profiles")
data class UserProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,
    
    @Embedded
    val address: Address? = null,
    
    @Column(name = "phone", length = 20)
    val phone: String? = null,
    
    @Column(name = "bio", columnDefinition = "TEXT")
    val bio: String? = null
)
```

## 🚀 실습 프로젝트: 블로그 시스템 엔티티 모델링

### 1. 프로젝트 구조
```
step-03-jpa-entities/
├── src/main/kotlin/com/example/jpaentities/
│   ├── JpaEntitiesApplication.kt
│   ├── entity/
│   │   ├── User.kt
│   │   ├── Post.kt
│   │   ├── Comment.kt
│   │   ├── Category.kt
│   │   └── UserProfile.kt
│   ├── enums/
│   │   └── UserStatus.kt
│   └── embeddable/
│       └── Address.kt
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
```

### 3. 엔티티 관계도
```
User (1) -----> (N) Post
  |                    |
  |                    |
  v                    v
UserProfile (1)    Comment (N)
  |
  v
Address (Embedded)
```

## 📝 과제

1. **기본 엔티티 구현**
   - User, Post, Comment 엔티티를 완성해보세요
   - 적절한 관계 설정과 제약 조건을 추가해보세요

2. **고급 관계 설정**
   - Category와 Post의 N:M 관계를 구현해보세요
   - UserProfile과 Address 임베디드 타입을 추가해보세요

3. **데이터 검증**
   - @NotNull, @Size 등의 검증 어노테이션을 추가해보세요
   - 비즈니스 로직에 맞는 제약 조건을 설정해보세요

## 🔍 학습 체크리스트

- [ ] JPA 엔티티의 기본 구조를 이해했는가?
- [ ] @Entity, @Table, @Id, @GeneratedValue를 사용할 수 있는가?
- [ ] @OneToMany, @ManyToOne 관계를 설정할 수 있는가?
- [ ] @ManyToMany 관계를 구현할 수 있는가?
- [ ] @Embedded와 @Embeddable을 사용할 수 있는가?
- [ ] 코틀린의 null 안전성을 JPA와 함께 활용할 수 있는가?

## 📖 추가 학습 자료

- [JPA 공식 문서](https://docs.oracle.com/javaee/7/api/javax/persistence/package-summary.html)
- [Hibernate 사용자 가이드](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)

---

**다음 단계**: 4단계에서는 Repository 패턴과 데이터베이스 연동을 다룹니다.
