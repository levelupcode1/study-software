package com.example.jpaentities.entity

import com.example.jpaentities.embeddable.Address
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.LocalDateTime

/**
 * 사용자 프로필 엔티티
 */
@Entity
@Table(name = "user_profiles")
data class UserProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,
    
    @Embedded
    val address: Address? = null,
    
    @Column(name = "phone", length = 20)
    val phone: String? = null,
    
    @Column(name = "bio", columnDefinition = "TEXT")
    val bio: String? = null,
    
    @Column(name = "website", length = 255)
    val website: String? = null,
    
    @Column(name = "birth_date")
    val birthDate: LocalDateTime? = null,
    
    @CreationTimestamp
    @Column(name = "created_at")
    val createdAt: LocalDateTime? = null,
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime? = null
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this(
        null, User(), null, null, null, null, null, null, null
    )
    
    /**
     * 프로필 요약 정보 반환
     */
    fun getSummary(): String {
        val addressInfo = address?.getFullAddress() ?: "주소 정보 없음"
        val phoneInfo = phone ?: "전화번호 없음"
        val bioInfo = bio ?: "소개 없음"
        
        return """
            사용자: ${user.name}
            전화번호: $phoneInfo
            주소: $addressInfo
            소개: $bioInfo
        """.trimIndent()
    }
    
    /**
     * 주소가 설정되어 있는지 확인
     */
    fun hasAddress(): Boolean {
        return address != null
    }
    
    /**
     * 연락처 정보가 있는지 확인
     */
    fun hasContactInfo(): Boolean {
        return phone != null || website != null
    }
}
