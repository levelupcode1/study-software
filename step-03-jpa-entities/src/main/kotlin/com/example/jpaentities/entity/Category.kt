package com.example.jpaentities.entity

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

/**
 * 카테고리 엔티티
 */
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
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null,
    
    // N:M 관계 - 이 카테고리에 속한 게시글들
    @ManyToMany(mappedBy = "categories")
    val posts: MutableList<Post> = mutableListOf()
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this(null, "", null, null, null, mutableListOf())
    
    /**
     * 카테고리 정보 반환
     */
    fun getInfo(): String {
        return "카테고리: $name\n설명: ${description ?: "설명 없음"}\n게시글 수: ${posts.size}"
    }
    
    /**
     * 게시글 수 반환
     */
    fun getPostCount(): Int {
        return posts.size
    }
    
    /**
     * 게시글 추가
     */
    fun addPost(post: Post) {
        posts.add(post)
        post.categories.add(this)
    }
    
    /**
     * 게시글 제거
     */
    fun removePost(post: Post) {
        posts.remove(post)
        post.categories.remove(this)
    }
}
