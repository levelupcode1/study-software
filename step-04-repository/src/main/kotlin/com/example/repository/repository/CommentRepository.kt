package com.example.repository.repository

import com.example.repository.entity.Comment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface CommentRepository : JpaRepository<Comment, Long> {
    
    // 메서드 이름 기반 쿼리
    fun findByPostId(postId: Long): List<Comment>
    fun findByAuthorId(authorId: Long): List<Comment>
    fun findByPostIdOrderByCreatedAtDesc(postId: Long): List<Comment>
    
    // JPQL 쿼리
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId ORDER BY c.createdAt DESC")
    fun findCommentsByPostIdOrderByCreatedAtDesc(@Param("postId") postId: Long): List<Comment>
    
    @Query("SELECT c FROM Comment c WHERE c.author.name = :authorName")
    fun findByAuthorName(@Param("authorName") authorName: String): List<Comment>
    
    @Query("SELECT c FROM Comment c WHERE c.content LIKE %:keyword%")
    fun searchByContent(@Param("keyword") keyword: String): List<Comment>
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.post.id = :postId")
    fun countByPostId(@Param("postId") postId: Long): Long
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.author.id = :authorId")
    fun countByAuthorId(@Param("authorId") authorId: Long): Long
    
    // 네이티브 쿼리
    @Query(
        value = "SELECT c.*, u.name as author_name FROM comments c JOIN users u ON c.author_id = u.id WHERE c.post_id = :postId ORDER BY c.created_at DESC",
        nativeQuery = true
    )
    fun findCommentsWithAuthorByPostId(@Param("postId") postId: Long): List<Map<String, Any>>
    
    @Query(
        value = "SELECT c.*, p.title as post_title FROM comments c JOIN posts p ON c.post_id = p.id WHERE c.author_id = :authorId",
        nativeQuery = true
    )
    fun findCommentsWithPostByAuthorId(@Param("authorId") authorId: Long): List<Map<String, Any>>
    
    // 복합 조건 쿼리
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId AND c.author.id = :authorId")
    fun findByPostIdAndAuthorId(@Param("postId") postId: Long, @Param("authorId") authorId: Long): List<Comment>
    
    @Query("SELECT c FROM Comment c WHERE c.createdAt >= :startDate AND c.createdAt <= :endDate")
    fun findCommentsByDateRange(@Param("startDate") startDate: String, @Param("endDate") endDate: String): List<Comment>
}
