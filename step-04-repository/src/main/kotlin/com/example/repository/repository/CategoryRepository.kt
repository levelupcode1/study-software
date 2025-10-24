package com.example.repository.repository

import com.example.repository.entity.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    
    // 메서드 이름 기반 쿼리
    fun findByName(name: String): Category?
    fun findByNameContainingIgnoreCase(name: String): List<Category>
    fun findByNameOrderByCreatedAtDesc(name: String): List<Category>
    
    // JPQL 쿼리
    @Query("SELECT c FROM Category c WHERE c.name = :name")
    fun findByNameJPQL(@Param("name") name: String): Category?
    
    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.posts WHERE c.id = :id")
    fun findByIdWithPosts(@Param("id") id: Long): Category?
    
    @Query("SELECT c FROM Category c WHERE c.description LIKE %:keyword%")
    fun searchByDescription(@Param("keyword") keyword: String): List<Category>
    
    @Query("SELECT c FROM Category c ORDER BY SIZE(c.posts) DESC")
    fun findCategoriesOrderByPostCount(): List<Category>
    
    @Query("SELECT COUNT(c) FROM Category c")
    fun getTotalCategoryCount(): Long
    
    // 네이티브 쿼리
    @Query(
        value = "SELECT c.*, COUNT(pc.post_id) as post_count FROM categories c LEFT JOIN post_categories pc ON c.id = pc.category_id GROUP BY c.id ORDER BY post_count DESC",
        nativeQuery = true
    )
    fun findCategoriesWithPostCount(): List<Map<String, Any>>
    
    @Query(
        value = "SELECT c.* FROM categories c WHERE c.name LIKE %:keyword% OR c.description LIKE %:keyword%",
        nativeQuery = true
    )
    fun searchCategoriesByKeyword(@Param("keyword") keyword: String): List<Category>
    
    // 복합 조건 쿼리
    @Query("SELECT c FROM Category c WHERE c.name = :name AND c.description IS NOT NULL")
    fun findByNameWithDescription(@Param("name") name: String): List<Category>
    
    @Query("SELECT c FROM Category c WHERE SIZE(c.posts) > :minPostCount")
    fun findCategoriesWithMinPostCount(@Param("minPostCount") minPostCount: Long): List<Category>
}
