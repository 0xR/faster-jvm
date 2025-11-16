package com.example

interface UserRepository {
    // Find user by username
    suspend fun findByUsername(username: String): User?
    
    // Find user by email
    suspend fun findByEmail(email: String): User?
    
    // Find users by username containing (case-insensitive search)
    suspend fun findByUsernameContainingIgnoreCase(username: String): List<User>
    
    // Find users by email domain
    suspend fun findByEmailDomain(domain: String): List<User>
    
    // Get all users ordered by creation date
    suspend fun findAllOrderByCreatedAtDesc(): List<User>
    
    // Save user
    suspend fun save(user: User): User
    
    // Find user by ID
    suspend fun findById(id: Long): User?
    
    // Count total users
    suspend fun count(): Long
    
    // Delete user by ID
    suspend fun deleteById(id: Long): Boolean
}