package com.example

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class User(
    val id: Long? = null,
    val username: String,
    val email: String,
    val createdAt: String? = null // Using String for serialization, will convert from/to LocalDateTime in service layer
)

// Request DTOs
@Serializable
data class CreateUserRequest(
    val username: String,
    val email: String
)

@Serializable
data class UpdateEmailRequest(
    val email: String
)

// Response DTOs  
@Serializable
data class ErrorResponse(
    val error: String
)

@Serializable
data class UserStats(
    val totalUsers: Long,
    val recentUsersCount: Int
)