package com.example.restcontroller.dto

import java.time.LocalDateTime

/**
 * 게시글 데이터 전송 객체
 */
data class PostDto(
    val id: Long? = null,
    val title: String,
    val content: String,
    val authorId: Long,
    val createdAt: LocalDateTime? = null,
    val updatedAt: LocalDateTime? = null
)

/**
 * 게시글 생성 요청 DTO
 */
data class CreatePostRequest(
    val title: String,
    val content: String,
    val authorId: Long
)

/**
 * 게시글 수정 요청 DTO
 */
data class UpdatePostRequest(
    val title: String?,
    val content: String?
)
