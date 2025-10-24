package com.example.jpaentities.entity

import com.example.jpaentities.enums.UserStatus
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

/**
 * 사용자 엔티티
 */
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
    val updatedAt: LocalDateTime? = null,
    
    // 1:N 관계 - 사용자가 작성한 게시글들
    @OneToMany(mappedBy = "author", cascade = [CascadeType.ALL], orphanRemoval = true)
    val posts: MutableList<Post> = mutableListOf(),
    
    // 1:N 관계 - 사용자가 작성한 댓글들
    @OneToMany(mappedBy = "author", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),
    
    // 1:1 관계 - 사용자 프로필
    @OneToOne(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val profile: UserProfile? = null
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this(
        null, "", "", 0, UserStatus.ACTIVE, 
        null, null, mutableListOf(), mutableListOf(), null
    )
    
    /**
     * 사용자 소개 문자열 반환
     */
    fun getIntroduction(): String {
        return "안녕하세요! 저는 $name이고, ${age}살입니다. 이메일은 $email입니다."
    }
    
    /**
     * 활성 사용자인지 확인
     */
    fun isActive(): Boolean {
        return status == UserStatus.ACTIVE
    }
    
    /**
     * 게시글 추가
     */
    fun addPost(post: Post) {
        posts.add(post)
        post.author = this
    }
    
    /**
     * 댓글 추가
     */
    fun addComment(comment: Comment) {
        comments.add(comment)
        comment.author = this
    }
}
