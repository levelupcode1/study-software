package com.example.restcontroller.dto

/**
 * 사용자 데이터 전송 객체
 */
data class UserDto(
    val id: Long? = null,
    val name: String,
    val email: String,
    val age: Int
)

/**
 * 사용자 생성 요청 DTO
 */
data class CreateUserRequest(
    val name: String,
    val email: String,
    val age: Int
)

/**
 * 사용자 수정 요청 DTO
 */
data class UpdateUserRequest(
    val name: String?,
    val email: String?,
    val age: Int?
)

/**
 * 사용자 검색 요청 DTO
 */
data class UserSearchRequest(
    val name: String?,
    val email: String?,
    val minAge: Int?,
    val maxAge: Int?
)
