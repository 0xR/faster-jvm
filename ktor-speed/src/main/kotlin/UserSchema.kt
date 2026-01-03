package com.example

import io.vertx.kotlin.coroutines.await
import io.vertx.sqlclient.Row
import io.vertx.sqlclient.Tuple
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// PostgreSQL implementation of UserRepository using Vert.x SQL Client
class PostgresUserRepository : UserRepository {
    
    private fun rowToUser(row: Row): User {
        return User(
            id = row.getLong("id"),
            username = row.getString("username"),
            email = row.getString("email"),
            createdAt = row.getLocalDateTime("created_at").format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        )
    }
    
    override suspend fun findByUsername(username: String): User? {
        val result = pgPool.preparedQuery("SELECT * FROM users WHERE username = $1 LIMIT 1")
            .execute(Tuple.of(username))
            .await()
        
        return result.firstOrNull()?.let { rowToUser(it) }
    }
    
    override suspend fun findByEmail(email: String): User? {
        val result = pgPool.preparedQuery("SELECT * FROM users WHERE email = $1 LIMIT 1")
            .execute(Tuple.of(email))
            .await()
        
        return result.firstOrNull()?.let { rowToUser(it) }
    }
    
    override suspend fun findByUsernameContainingIgnoreCase(username: String): List<User> {
        val result = pgPool.preparedQuery("SELECT * FROM users WHERE LOWER(username) LIKE LOWER($1)")
            .execute(Tuple.of("%$username%"))
            .await()
        
        return result.map { rowToUser(it) }
    }
    
    override suspend fun findByEmailDomain(domain: String): List<User> {
        val result = pgPool.preparedQuery("SELECT * FROM users WHERE email LIKE $1")
            .execute(Tuple.of("%@$domain"))
            .await()
        
        return result.map { rowToUser(it) }
    }
    
    override suspend fun findAllOrderByCreatedAtDesc(): List<User> {
        val result = pgPool.query("SELECT * FROM users ORDER BY created_at DESC")
            .execute()
            .await()
        
        return result.map { rowToUser(it) }
    }
    
    override suspend fun save(user: User): User {
        return if (user.id == null) {
            // Create new user
            val result = pgPool.preparedQuery(
                "INSERT INTO users (username, email, created_at) VALUES ($1, $2, $3) RETURNING *"
            ).execute(Tuple.of(user.username, user.email, LocalDateTime.now()))
                .await()
            
            result.first().let { rowToUser(it) }
        } else {
            // Update existing user
            val result = pgPool.preparedQuery(
                "UPDATE users SET username = $1, email = $2 WHERE id = $3 RETURNING *"
            ).execute(Tuple.of(user.username, user.email, user.id))
                .await()
            
            result.first().let { rowToUser(it) }
        }
    }
    
    override suspend fun findById(id: Long): User? {
        val result = pgPool.preparedQuery("SELECT * FROM users WHERE id = $1")
            .execute(Tuple.of(id))
            .await()
        
        return result.firstOrNull()?.let { rowToUser(it) }
    }
    
    override suspend fun count(): Long {
        val result = pgPool.query("SELECT COUNT(*) as count FROM users")
            .execute()
            .await()
        
        return result.first().getLong("count")
    }
    
    override suspend fun deleteById(id: Long): Boolean {
        val result = pgPool.preparedQuery("DELETE FROM users WHERE id = $1")
            .execute(Tuple.of(id))
            .await()
        
        return result.rowCount() == 1
    }
}