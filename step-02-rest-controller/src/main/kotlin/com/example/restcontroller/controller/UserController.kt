package com.example.restcontroller.controller

import com.example.restcontroller.dto.*
import com.example.restcontroller.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
class UserController(private val userService: UserService) {
    
    /**
     * 모든 사용자 조회
     * GET /api/users
     */
    @GetMapping
    fun getAllUsers(): ResponseEntity<List<UserDto>> {
        val users = userService.getAllUsers()
        return ResponseEntity.ok(users)
    }
    
    /**
     * 특정 사용자 조회
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    fun getUserById(@PathVariable id: Long): ResponseEntity<UserDto> {
        val user = userService.getUserById(id)
        return if (user != null) {
            ResponseEntity.ok(user)
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 새 사용자 생성
     * POST /api/users
     */
    @PostMapping
    fun createUser(@RequestBody request: CreateUserRequest): ResponseEntity<UserDto> {
        return try {
            val user = userService.createUser(request)
            ResponseEntity.status(HttpStatus.CREATED).body(user)
        } catch (e: Exception) {
            ResponseEntity.badRequest().build()
        }
    }
    
    /**
     * 사용자 정보 수정
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: Long,
        @RequestBody request: UpdateUserRequest
    ): ResponseEntity<UserDto> {
        val updatedUser = userService.updateUser(id, request)
        return if (updatedUser != null) {
            ResponseEntity.ok(updatedUser)
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 사용자 삭제
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        val deleted = userService.deleteUser(id)
        return if (deleted) {
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
    
    /**
     * 사용자 검색
     * GET /api/users/search
     */
    @GetMapping("/search")
    fun searchUsers(
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) minAge: Int?,
        @RequestParam(required = false) maxAge: Int?
    ): ResponseEntity<List<UserDto>> {
        val request = UserSearchRequest(name, email, minAge, maxAge)
        val users = userService.searchUsers(request)
        return ResponseEntity.ok(users)
    }
    
    /**
     * 이름으로 사용자 검색
     * GET /api/users/search/name/{name}
     */
    @GetMapping("/search/name/{name}")
    fun searchUsersByName(@PathVariable name: String): ResponseEntity<List<UserDto>> {
        val users = userService.getUserByName(name)
        return ResponseEntity.ok(users)
    }
    
    /**
     * 이메일로 사용자 검색
     * GET /api/users/search/email/{email}
     */
    @GetMapping("/search/email/{email}")
    fun getUserByEmail(@PathVariable email: String): ResponseEntity<UserDto> {
        val user = userService.getUserByEmail(email)
        return if (user != null) {
            ResponseEntity.ok(user)
        } else {
            ResponseEntity.notFound().build()
        }
    }
}
