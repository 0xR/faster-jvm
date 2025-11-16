package com.example

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.testing.*
import kotlin.test.*
import kotlinx.serialization.json.Json

class UserManagementTest {

    private fun ApplicationTestBuilder.setupTestClient(): HttpClient {
        application {
            module()
        }
        return createClient {
            install(ContentNegotiation) {
                json()
            }
        }
    }

    @Test
    fun testCreateUserAndFindByDomain() = testApplication {
        val client = setupTestClient()

        // Create test users with different email domains
        val user1 = CreateUserRequest("testuser1", "testuser1@example.com")
        val user2 = CreateUserRequest("testuser2", "testuser2@example.com")
        val user3 = CreateUserRequest("testuser3", "testuser3@gmail.com")

        // Create users via API
        val response1 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user1)
        }
        
        val response2 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user2)
        }
        
        val response3 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user3)
        }
        
        // Verify users were created successfully
        assertEquals(HttpStatusCode.Created, response1.status)
        assertEquals(HttpStatusCode.Created, response2.status)
        assertEquals(HttpStatusCode.Created, response3.status)
        
        val savedUser1 = Json.decodeFromString<User>(response1.bodyAsText())
        val savedUser2 = Json.decodeFromString<User>(response2.bodyAsText())
        val savedUser3 = Json.decodeFromString<User>(response3.bodyAsText())
        
        assertNotNull(savedUser1.id)
        assertNotNull(savedUser2.id)
        assertNotNull(savedUser3.id)
        assertEquals("testuser1@example.com", savedUser1.email)
        assertEquals("testuser2@example.com", savedUser2.email)
        assertEquals("testuser3@gmail.com", savedUser3.email)
        
        // Find users by domain "example.com"
        val exampleDomainResponse = client.get("/api/users/by-domain?domain=example.com")
        assertEquals(HttpStatusCode.OK, exampleDomainResponse.status)
        
        val exampleDomainUsers = Json.decodeFromString<List<User>>(exampleDomainResponse.bodyAsText())
        
        // Verify results
        assertEquals(2, exampleDomainUsers.size)
        assertTrue(exampleDomainUsers.any { it.email == "testuser1@example.com" })
        assertTrue(exampleDomainUsers.any { it.email == "testuser2@example.com" })
        assertFalse(exampleDomainUsers.any { it.email == "testuser3@gmail.com" })
        
        // Find users by domain "gmail.com"
        val gmailDomainResponse = client.get("/api/users/by-domain?domain=gmail.com")
        assertEquals(HttpStatusCode.OK, gmailDomainResponse.status)
        
        val gmailDomainUsers = Json.decodeFromString<List<User>>(gmailDomainResponse.bodyAsText())
        
        // Verify results
        assertEquals(1, gmailDomainUsers.size)
        assertEquals("testuser3@gmail.com", gmailDomainUsers[0].email)
        
        // Test with non-existent domain
        val nonExistentDomainResponse = client.get("/api/users/by-domain?domain=nonexistent.com")
        assertEquals(HttpStatusCode.OK, nonExistentDomainResponse.status)
        
        val nonExistentDomainUsers = Json.decodeFromString<List<User>>(nonExistentDomainResponse.bodyAsText())
        assertTrue(nonExistentDomainUsers.isEmpty())
    }
    
    @Test
    fun testUserSearch() = testApplication {
        val client = setupTestClient()

        // Create a test user
        val user = CreateUserRequest("searchuser", "search@example.com")
        val createResponse = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)
        
        // Search for the user
        val searchResponse = client.get("/api/users/search?username=search")
        assertEquals(HttpStatusCode.OK, searchResponse.status)
        
        val foundUsers = Json.decodeFromString<List<User>>(searchResponse.bodyAsText())
        assertEquals(1, foundUsers.size)
        assertEquals("searchuser", foundUsers[0].username)
    }
    
    @Test
    fun testUserStats() = testApplication {
        val client = setupTestClient()

        // Get initial stats
        val statsResponse = client.get("/api/users/stats")
        assertEquals(HttpStatusCode.OK, statsResponse.status)
        
        val stats = Json.decodeFromString<UserStats>(statsResponse.bodyAsText())
        assertTrue(stats.totalUsers >= 0)
        assertTrue(stats.recentUsersCount >= 0)
    }
    
    @Test
    fun testDuplicateUsernameValidation() = testApplication {
        val client = setupTestClient()

        // Create first user
        val user1 = CreateUserRequest("duplicatetest", "first@example.com")
        val response1 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user1)
        }
        assertEquals(HttpStatusCode.Created, response1.status)
        
        // Try to create second user with same username
        val user2 = CreateUserRequest("duplicatetest", "second@example.com")
        val response2 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user2)
        }
        assertEquals(HttpStatusCode.BadRequest, response2.status)
        
        val error = Json.decodeFromString<ErrorResponse>(response2.bodyAsText())
        assertEquals("Username already exists", error.error)
    }
    
    @Test
    fun testDuplicateEmailValidation() = testApplication {
        val client = setupTestClient()

        // Create first user
        val user1 = CreateUserRequest("emailtest1", "duplicate@example.com")
        val response1 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user1)
        }
        assertEquals(HttpStatusCode.Created, response1.status)
        
        // Try to create second user with same email
        val user2 = CreateUserRequest("emailtest2", "duplicate@example.com")
        val response2 = client.post("/api/users/create") {
            contentType(ContentType.Application.Json)
            setBody(user2)
        }
        assertEquals(HttpStatusCode.BadRequest, response2.status)
        
        val error = Json.decodeFromString<ErrorResponse>(response2.bodyAsText())
        assertEquals("Email already exists", error.error)
    }
}