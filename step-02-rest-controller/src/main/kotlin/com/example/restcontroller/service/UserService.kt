package com.example.restcontroller.service

import com.example.restcontroller.dto.*
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class UserService {
    private val users = mutableListOf<UserDto>()
    private var nextId = 1L
    
    init {
        // 샘플 데이터 추가
        createUser(CreateUserRequest("김철수", "kim@example.com", 30))
        createUser(CreateUserRequest("이영희", "lee@example.com", 25))
        createUser(CreateUserRequest("박민수", "park@example.com", 35))
    }
    
    fun getAllUsers(): List<UserDto> = users.toList()
    
    fun getUserById(id: Long): UserDto? = users.find { it.id == id }
    
    fun createUser(request: CreateUserRequest): UserDto {
        val user = UserDto(
            id = nextId++,
            name = request.name,
            email = request.email,
            age = request.age
        )
        users.add(user)
        return user
    }
    
    fun updateUser(id: Long, request: UpdateUserRequest): UserDto? {
        val index = users.indexOfFirst { it.id == id }
        if (index == -1) return null
        
        val existingUser = users[index]
        val updatedUser = existingUser.copy(
            name = request.name ?: existingUser.name,
            email = request.email ?: existingUser.email,
            age = request.age ?: existingUser.age
        )
        users[index] = updatedUser
        return updatedUser
    }
    
    fun deleteUser(id: Long): Boolean {
        return users.removeIf { it.id == id }
    }
    
    fun searchUsers(request: UserSearchRequest): List<UserDto> {
        return users.filter { user ->
            (request.name == null || user.name.contains(request.name, ignoreCase = true)) &&
            (request.email == null || user.email.contains(request.email, ignoreCase = true)) &&
            (request.minAge == null || user.age >= request.minAge) &&
            (request.maxAge == null || user.age <= request.maxAge)
        }
    }
    
    fun getUserByName(name: String): List<UserDto> {
        return users.filter { it.name.contains(name, ignoreCase = true) }
    }
    
    fun getUserByEmail(email: String): UserDto? {
        return users.find { it.email.equals(email, ignoreCase = true) }
    }
}
