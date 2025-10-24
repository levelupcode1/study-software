package com.example.repository.repository

import com.example.repository.entity.Post
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface PostRepository : JpaRepository<Post, Long> {
    
    // 메서드 이름 기반 쿼리
    fun findByTitleContainingIgnoreCase(title: String): List<Post>
    fun findByAuthorId(authorId: Long): List<Post>
    fun findByTitleOrderByCreatedAtDesc(title: String): List<Post>
    
    // JPQL 쿼리
    @Query("SELECT p FROM Post p WHERE p.author.name = :authorName")
    fun findByAuthorName(@Param("authorName") authorName: String): List<Post>
    
    @Query("SELECT p FROM Post p WHERE p.title LIKE %:keyword% OR p.content LIKE %:keyword%")
    fun searchByKeyword(@Param("keyword") keyword: String): List<Post>
    
    @Query("SELECT p FROM Post p JOIN p.categories c WHERE c.name = :categoryName")
    fun findByCategoryName(@Param("categoryName") categoryName: String): List<Post>
    
    @Query("SELECT p FROM Post p LEFT JOIN FETCH p.comments WHERE p.id = :id")
    fun findByIdWithComments(@Param("id") id: Long): Post?
    
    @Query("SELECT p FROM Post p LEFT JOIN FETCH p.categories WHERE p.id = :id")
    fun findByIdWithCategories(@Param("id") id: Long): Post?
    
    @Query("SELECT COUNT(p) FROM Post p WHERE p.author.id = :authorId")
    fun countByAuthorId(@Param("authorId") authorId: Long): Long
    
    @Query("SELECT p FROM Post p ORDER BY p.createdAt DESC")
    fun findLatestPosts(pageable: Pageable): Page<Post>
    
    // 네이티브 쿼리
    @Query(
        value = "SELECT p.*, u.name as author_name FROM posts p JOIN users u ON p.author_id = u.id ORDER BY p.created_at DESC LIMIT :limit",
        nativeQuery = true
    )
    fun findLatestPostsWithAuthor(@Param("limit") limit: Int): List<Map<String, Any>>
    
    @Query(
        value = "SELECT p.*, COUNT(c.id) as comment_count FROM posts p LEFT JOIN comments c ON p.id = c.post_id GROUP BY p.id ORDER BY comment_count DESC",
        nativeQuery = true
    )
    fun findPostsOrderByCommentCount(): List<Map<String, Any>>
    
    // 복합 조건 쿼리
    @Query("SELECT p FROM Post p WHERE p.author.id = :authorId AND p.title LIKE %:keyword%")
    fun findByAuthorIdAndTitleContaining(@Param("authorId") authorId: Long, @Param("keyword") keyword: String): List<Post>
    
    @Query("SELECT p FROM Post p WHERE p.createdAt >= :startDate AND p.createdAt <= :endDate")
    fun findPostsByDateRange(@Param("startDate") startDate: String, @Param("endDate") endDate: String): List<Post>
}
