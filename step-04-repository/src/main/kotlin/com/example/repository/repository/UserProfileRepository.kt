package com.example.repository.repository

import com.example.repository.entity.UserProfile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface UserProfileRepository : JpaRepository<UserProfile, Long> {
    
    // 메서드 이름 기반 쿼리
    fun findByUserId(userId: Long): UserProfile?
    fun findByPhone(phone: String): List<UserProfile>
    fun findByPhoneContaining(phone: String): List<UserProfile>
    
    // JPQL 쿼리
    @Query("SELECT up FROM UserProfile up WHERE up.user.id = :userId")
    fun findByUserIdJPQL(@Param("userId") userId: Long): UserProfile?
    
    @Query("SELECT up FROM UserProfile up LEFT JOIN FETCH up.user WHERE up.id = :id")
    fun findByIdWithUser(@Param("id") id: Long): UserProfile?
    
    @Query("SELECT up FROM UserProfile up WHERE up.phone IS NOT NULL")
    fun findProfilesWithPhone(): List<UserProfile>
    
    @Query("SELECT up FROM UserProfile up WHERE up.address IS NOT NULL")
    fun findProfilesWithAddress(): List<UserProfile>
    
    @Query("SELECT up FROM UserProfile up WHERE up.bio IS NOT NULL AND up.bio != ''")
    fun findProfilesWithBio(): List<UserProfile>
    
    // 네이티브 쿼리
    @Query(
        value = "SELECT up.*, u.name as user_name, u.email FROM user_profiles up JOIN users u ON up.user_id = u.id WHERE up.phone IS NOT NULL",
        nativeQuery = true
    )
    fun findProfilesWithPhoneAndUserInfo(): List<Map<String, Any>>
    
    @Query(
        value = "SELECT up.*, u.name as user_name FROM user_profiles up JOIN users u ON up.user_id = u.id WHERE up.address_city = :city",
        nativeQuery = true
    )
    fun findProfilesByCity(@Param("city") city: String): List<Map<String, Any>>
    
    // 복합 조건 쿼리
    @Query("SELECT up FROM UserProfile up WHERE up.phone IS NOT NULL AND up.address IS NOT NULL")
    fun findCompleteProfiles(): List<UserProfile>
    
    @Query("SELECT up FROM UserProfile up WHERE up.user.name LIKE %:userName%")
    fun findProfilesByUserName(@Param("userName") userName: String): List<UserProfile>
    
    @Query("SELECT up FROM UserProfile up WHERE up.birthDate IS NOT NULL")
    fun findProfilesWithBirthDate(): List<UserProfile>
}
