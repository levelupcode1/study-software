package com.example.jpaentities.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

/**
 * 게시글 엔티티
 */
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
    var author: User,
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null,
    
    // 1:N 관계 - 게시글의 댓글들
    @OneToMany(mappedBy = "post", cascade = [CascadeType.ALL], orphanRemoval = true)
    val comments: MutableList<Comment> = mutableListOf(),
    
    // N:M 관계 - 게시글의 카테고리들
    @ManyToMany
    @JoinTable(
        name = "post_categories",
        joinColumns = [JoinColumn(name = "post_id")],
        inverseJoinColumns = [JoinColumn(name = "category_id")]
    )
    val categories: MutableList<Category> = mutableListOf()
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this(
        null, "", "", User(), null, null, mutableListOf(), mutableListOf()
    )
    
    /**
     * 게시글 요약 정보 반환
     */
    fun getSummary(): String {
        val summary = if (content.length > 100) {
            content.substring(0, 100) + "..."
        } else {
            content
        }
        return "제목: $title\n내용: $summary"
    }
    
    /**
     * 댓글 수 반환
     */
    fun getCommentCount(): Int {
        return comments.size
    }
    
    /**
     * 댓글 추가
     */
    fun addComment(comment: Comment) {
        comments.add(comment)
        comment.post = this
    }
    
    /**
     * 카테고리 추가
     */
    fun addCategory(category: Category) {
        categories.add(category)
        category.posts.add(this)
    }
    
    /**
     * 카테고리 제거
     */
    fun removeCategory(category: Category) {
        categories.remove(category)
        category.posts.remove(this)
    }
}
