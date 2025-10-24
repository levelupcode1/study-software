package com.example.repository.repository

import com.example.repository.entity.User
import com.example.repository.enums.UserStatus
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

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
    fun findByStatus(status: UserStatus, pageable: Pageable): Page<User>
    
    // JPQL 쿼리
    @Query("SELECT u FROM User u WHERE u.status = :status")
    fun findActiveUsers(@Param("status") status: UserStatus): List<User>
    
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.posts WHERE u.id = :id")
    fun findByIdWithPosts(@Param("id") id: Long): User?
    
    @Query("SELECT u FROM User u WHERE u.age >= :minAge AND u.age <= :maxAge")
    fun findUsersByAgeRange(@Param("minAge") minAge: Int, @Param("maxAge") maxAge: Int): List<User>
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status")
    fun countByStatus(@Param("status") status: UserStatus): Long
    
    // 네이티브 쿼리
    @Query(
        value = "SELECT * FROM users WHERE created_at >= :date ORDER BY created_at DESC",
        nativeQuery = true
    )
    fun findUsersCreatedAfter(@Param("date") date: String): List<User>
    
    @Query(
        value = "SELECT u.*, COUNT(p.id) as post_count FROM users u LEFT JOIN posts p ON u.id = p.author_id GROUP BY u.id",
        nativeQuery = true
    )
    fun findUsersWithPostCount(): List<Map<String, Any>>
    
    // 벌크 연산
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.status = :status WHERE u.age < :age")
    fun updateStatusByAge(@Param("status") status: UserStatus, @Param("age") age: Int): Int
    
    @Modifying
    @Transactional
    @Query("DELETE FROM User u WHERE u.status = :status")
    fun deleteByStatus(@Param("status") status: UserStatus): Int
    
    // 존재 여부 확인
    fun existsByEmail(email: String): Boolean
    fun existsByNameAndEmail(name: String, email: String): Boolean
}
