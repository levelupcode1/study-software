package com.example.jpaentities.embeddable

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

/**
 * 주소 정보를 담는 임베디드 타입
 */
@Embeddable
data class Address(
    @Column(name = "street", length = 200)
    val street: String,
    
    @Column(name = "city", length = 100)
    val city: String,
    
    @Column(name = "zip_code", length = 20)
    val zipCode: String,
    
    @Column(name = "country", length = 100)
    val country: String
) {
    // 기본 생성자 (JPA 요구사항)
    constructor() : this("", "", "", "")
    
    /**
     * 전체 주소를 문자열로 반환
     */
    fun getFullAddress(): String {
        return "$country $city $street ($zipCode)"
    }
}
