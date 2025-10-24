package com.example.jpaentities.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

/**
 * 댓글 엔티티
 */
@Entity
@Table(name = "comments")
data class Comment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    val content: String,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    var author: User,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    var post: Post,
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this(null, "", User(), Post(), null, null)
    
    /**
     * 댓글 작성자 이름 반환
     */
    fun getAuthorName(): String {
        return author.name
    }
    
    /**
     * 댓글이 속한 게시글 제목 반환
     */
    fun getPostTitle(): String {
        return post.title
    }
    
    /**
     * 댓글 요약 정보 반환
     */
    fun getSummary(): String {
        val summary = if (content.length > 50) {
            content.substring(0, 50) + "..."
        } else {
            content
        }
        return "작성자: ${getAuthorName()}\n내용: $summary"
    }
}
