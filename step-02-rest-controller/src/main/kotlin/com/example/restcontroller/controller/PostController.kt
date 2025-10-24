package com.example.restcontroller.controller

import com.example.restcontroller.dto.*
import com.example.restcontroller.service.PostService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/posts")
class PostController(private val postService: PostService) {
    
    /**
     * 모든 게시글 조회
     * GET /api/posts
     */
    @GetMapping
    fun getAllPosts(): ResponseEntity<List<PostDto>> {
        val posts = postService.getAllPosts()
        return ResponseEntity.ok(posts)
    }
    
    /**
     * 특정 게시글 조회
     * GET /api/posts/{id}
     */
    @GetMapping("/{id}")
    fun getPostById(@PathVariable id: Long): ResponseEntity<PostDto> {
        val post = postService.getPostById(id)
        return if (post != null) {
            ResponseEntity.ok(post)
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 새 게시글 생성
     * POST /api/posts
     */
    @PostMapping
    fun createPost(@RequestBody request: CreatePostRequest): ResponseEntity<PostDto> {
        return try {
            val post = postService.createPost(request)
            ResponseEntity.status(HttpStatus.CREATED).body(post)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }
    
    /**
     * 게시글 수정
     * PUT /api/posts/{id}
     */
    @PutMapping("/{id}")
    fun updatePost(
        @PathVariable id: Long,
        @RequestBody request: UpdatePostRequest
    ): ResponseEntity<PostDto> {
        val updatedPost = postService.updatePost(id, request)
        return if (updatedPost != null) {
            ResponseEntity.ok(updatedPost)
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 게시글 삭제
     * DELETE /api/posts/{id}
     */
    @DeleteMapping("/{id}")
    fun deletePost(@PathVariable id: Long): ResponseEntity<Void> {
        val deleted = postService.deletePost(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 특정 작성자의 게시글 조회
     * GET /api/posts/author/{authorId}
     */
    @GetMapping("/author/{authorId}")
    fun getPostsByAuthorId(@PathVariable authorId: Long): ResponseEntity<List<PostDto>> {
        val posts = postService.getPostsByAuthorId(authorId)
        return ResponseEntity.ok(posts)
    }
    
    /**
     * 제목으로 게시글 검색
     * GET /api/posts/search/title/{title}
     */
    @GetMapping("/search/title/{title}")
    fun searchPostsByTitle(@PathVariable title: String): ResponseEntity<List<PostDto>> {
        val posts = postService.searchPostsByTitle(title)
        return ResponseEntity.ok(posts)
    }
}
