package com.example

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureUserRouting(userRepository: UserRepository) {
    routing {
        route("/api/users") {
            // Get all users ordered by creation date
            get("/ordered") {
                try {
                    val users = userRepository.findAllOrderByCreatedAtDesc()
                    call.respond(HttpStatusCode.OK, users)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to fetch users: ${e.message}"))
                }
            }

            // Search users by username (case insensitive)
            get("/search") {
                val username = call.request.queryParameters["username"]
                if (username.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Username parameter is required"))
                    return@get
                }
                
                try {
                    val users = userRepository.findByUsernameContainingIgnoreCase(username)
                    call.respond(HttpStatusCode.OK, users)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to search users: ${e.message}"))
                }
            }

            // Get users by email domain
            get("/by-domain") {
                val domain = call.request.queryParameters["domain"]
                if (domain.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Domain parameter is required"))
                    return@get
                }
                
                try {
                    val users = userRepository.findByEmailDomain(domain)
                    call.respond(HttpStatusCode.OK, users)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to fetch users by domain: ${e.message}"))
                }
            }

            // Create a new user with validation
            post("/create") {
                try {
                    val request = call.receive<CreateUserRequest>()
                    
                    // Validate input
                    if (request.username.isBlank() || request.email.isBlank()) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Username and email are required"))
                        return@post
                    }
                    
                    // Check if username already exists
                    val existingByUsername = userRepository.findByUsername(request.username)
                    if (existingByUsername != null) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Username already exists"))
                        return@post
                    }
                    
                    // Check if email already exists
                    val existingByEmail = userRepository.findByEmail(request.email)
                    if (existingByEmail != null) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email already exists"))
                        return@post
                    }
                    
                    val newUser = User(username = request.username, email = request.email)
                    val savedUser = userRepository.save(newUser)
                    call.respond(HttpStatusCode.Created, savedUser)
                    
                } catch (e: Exception) {
                    when (e) {
                        is kotlinx.serialization.SerializationException -> {
                            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request format"))
                        }
                        else -> {
                            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to create user: ${e.message}"))
                        }
                    }
                }
            }

            // Update user email
            put("/{id}/email") {
                val idParam = call.parameters["id"]
                if (idParam == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("User ID is required"))
                    return@put
                }
                
                val id = idParam.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid user ID"))
                    return@put
                }
                
                try {
                    val request = call.receive<UpdateEmailRequest>()
                    
                    if (request.email.isBlank()) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email is required"))
                        return@put
                    }
                    
                    val existingUser = userRepository.findById(id)
                    if (existingUser == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("User not found"))
                        return@put
                    }
                    
                    // Check if new email already exists (excluding current user)
                    val existingUserWithEmail = userRepository.findByEmail(request.email)
                    if (existingUserWithEmail != null && existingUserWithEmail.id != id) {
                        call.respond(HttpStatusCode.BadRequest, ErrorResponse("Email already exists"))
                        return@put
                    }
                    
                    val updatedUser = existingUser.copy(email = request.email)
                    val savedUser = userRepository.save(updatedUser)
                    call.respond(HttpStatusCode.OK, savedUser)
                    
                } catch (e: Exception) {
                    when (e) {
                        is kotlinx.serialization.SerializationException -> {
                            call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid request format"))
                        }
                        else -> {
                            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to update user: ${e.message}"))
                        }
                    }
                }
            }

            // Get user statistics
            get("/stats") {
                try {
                    val totalUsers = userRepository.count()
                    val recentUsers = userRepository.findAllOrderByCreatedAtDesc()
                    
                    val stats = UserStats(
                        totalUsers = totalUsers,
                        recentUsersCount = minOf(5, recentUsers.size)
                    )
                    call.respond(HttpStatusCode.OK, stats)
                    
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to get user stats: ${e.message}"))
                }
            }

            // Get all users (basic endpoint)
            get {
                try {
                    val users = userRepository.findAllOrderByCreatedAtDesc()
                    call.respond(HttpStatusCode.OK, users)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to fetch users: ${e.message}"))
                }
            }

            // Get user by ID
            get("/{id}") {
                val idParam = call.parameters["id"]
                if (idParam == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("User ID is required"))
                    return@get
                }
                
                val id = idParam.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid user ID"))
                    return@get
                }
                
                try {
                    val user = userRepository.findById(id)
                    if (user == null) {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("User not found"))
                        return@get
                    }
                    call.respond(HttpStatusCode.OK, user)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to fetch user: ${e.message}"))
                }
            }

            // Delete user
            delete("/{id}") {
                val idParam = call.parameters["id"]
                if (idParam == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("User ID is required"))
                    return@delete
                }
                
                val id = idParam.toLongOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid user ID"))
                    return@delete
                }
                
                try {
                    val deleted = userRepository.deleteById(id)
                    if (deleted) {
                        call.respond(HttpStatusCode.NoContent)
                    } else {
                        call.respond(HttpStatusCode.NotFound, ErrorResponse("User not found"))
                    }
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Failed to delete user: ${e.message}"))
                }
            }
        }
    }
}