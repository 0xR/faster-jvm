package com.example;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.example.dto.request.CreateUserRequest;
import com.example.model.User;
import com.example.repository.UserRepository;
import io.micronaut.core.type.Argument;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MicronautUserTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Inject
    private UserRepository userRepository;

    @Test
    void testCreateUserAndFindByDomain() {
        // Create test users with different email domains via API
        CreateUserRequest user1Request = new CreateUserRequest("testuser1", "testuser1@example.com");
        CreateUserRequest user2Request = new CreateUserRequest("testuser2", "testuser2@example.com");
        CreateUserRequest user3Request = new CreateUserRequest("testuser3", "testuser3@gmail.com");

        // Create user 1 via POST /api/users/create
        HttpRequest<?> request1 = HttpRequest.POST("/api/users/create", user1Request);
        HttpResponse<User> response1 = client.toBlocking().exchange(request1, User.class);
        assertEquals(HttpStatus.CREATED, response1.status());
        User savedUser1 = response1.body();
        assertNotNull(savedUser1);
        assertNotNull(savedUser1.getId());
        assertEquals("testuser1", savedUser1.getUsername());
        assertEquals("testuser1@example.com", savedUser1.getEmail());

        // Create user 2
        HttpRequest<?> request2 = HttpRequest.POST("/api/users/create", user2Request);
        HttpResponse<User> response2 = client.toBlocking().exchange(request2, User.class);
        assertEquals(HttpStatus.CREATED, response2.status());
        User savedUser2 = response2.body();
        assertNotNull(savedUser2);
        assertNotNull(savedUser2.getId());
        assertEquals("testuser2", savedUser2.getUsername());
        assertEquals("testuser2@example.com", savedUser2.getEmail());

        // Create user 3
        HttpRequest<?> request3 = HttpRequest.POST("/api/users/create", user3Request);
        HttpResponse<User> response3 = client.toBlocking().exchange(request3, User.class);
        assertEquals(HttpStatus.CREATED, response3.status());
        User savedUser3 = response3.body();
        assertNotNull(savedUser3);
        assertNotNull(savedUser3.getId());
        assertEquals("testuser3", savedUser3.getUsername());
        assertEquals("testuser3@gmail.com", savedUser3.getEmail());

        // Find users by domain "example.com" via GET /api/users/by-domain?domain=example.com
        HttpRequest<?> domainRequest1 = HttpRequest.GET("/api/users/by-domain?domain=example.com");
        HttpResponse<List<User>> domainResponse1 = client.toBlocking().exchange(domainRequest1, Argument.listOf(User.class));
        assertEquals(HttpStatus.OK, domainResponse1.status());
        List<User> exampleDomainUsers = domainResponse1.body();
        assertNotNull(exampleDomainUsers);
        assertEquals(2, exampleDomainUsers.size());
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser1@example.com")));
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser2@example.com")));

        // Find users by domain "gmail.com"
        HttpRequest<?> domainRequest2 = HttpRequest.GET("/api/users/by-domain?domain=gmail.com");
        HttpResponse<List<User>> domainResponse2 = client.toBlocking().exchange(domainRequest2, Argument.listOf(User.class));
        assertEquals(HttpStatus.OK, domainResponse2.status());
        List<User> gmailDomainUsers = domainResponse2.body();
        assertNotNull(gmailDomainUsers);
        assertEquals(1, gmailDomainUsers.size());
        assertEquals("testuser3@gmail.com", gmailDomainUsers.get(0).getEmail());

        // Test with non-existent domain
        HttpRequest<?> domainRequest3 = HttpRequest.GET("/api/users/by-domain?domain=nonexistent.com");
        HttpResponse<List<User>> domainResponse3 = client.toBlocking().exchange(domainRequest3, Argument.listOf(User.class));
        assertEquals(HttpStatus.OK, domainResponse3.status());
        List<User> nonExistentDomainUsers = domainResponse3.body();
        assertNotNull(nonExistentDomainUsers);
        assertEquals(0, nonExistentDomainUsers.size());
    }
}
