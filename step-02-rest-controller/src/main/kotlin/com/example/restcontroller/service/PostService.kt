package com.example.restcontroller.service

import com.example.restcontroller.dto.*
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class PostService {
    private val posts = mutableListOf<PostDto>()
    private var nextId = 1L
    
    init {
        // 샘플 데이터 추가
        createPost(CreatePostRequest("첫 번째 게시글", "안녕하세요! 첫 번째 게시글입니다.", 1L))
        createPost(CreatePostRequest("두 번째 게시글", "두 번째 게시글의 내용입니다.", 2L))
        createPost(CreatePostRequest("세 번째 게시글", "세 번째 게시글입니다.", 1L))
    }
    
    fun getAllPosts(): List<PostDto> = posts.toList()
    
    fun getPostById(id: Long): PostDto? = posts.find { it.id == id }
    
    fun createPost(request: CreatePostRequest): PostDto {
        val now = LocalDateTime.now()
        val post = PostDto(
            id = nextId++,
            title = request.title,
            content = request.content,
            authorId = request.authorId,
            createdAt = now,
            updatedAt = now
        )
        posts.add(post)
        return post
    }
    
    fun updatePost(id: Long, request: UpdatePostRequest): PostDto? {
        val index = posts.indexOfFirst { it.id == id }
        if (index == -1) return null
        
        val existingPost = posts[index]
        val updatedPost = existingPost.copy(
            title = request.title ?: existingPost.title,
            content = request.content ?: existingPost.content,
            updatedAt = LocalDateTime.now()
        )
        posts[index] = updatedPost
        return updatedPost
    }
    
    fun deletePost(id: Long): Boolean {
        return posts.removeIf { it.id == id }
    }
    
    fun getPostsByAuthorId(authorId: Long): List<PostDto> {
        return posts.filter { it.authorId == authorId }
    }
    
    fun searchPostsByTitle(title: String): List<PostDto> {
        return posts.filter { it.title.contains(title, ignoreCase = true) }
    }
}
