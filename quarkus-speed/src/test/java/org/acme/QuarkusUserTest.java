package org.acme;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import io.quarkus.test.junit.QuarkusTest;
import org.acme.dto.request.CreateUserRequest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class QuarkusUserTest {
    @Test
    void testCreateUserAndFindByDomain() {
        // Create test users with different email domains via API
        CreateUserRequest user1Request = new CreateUserRequest("testuser1", "testuser1@example.com");
        CreateUserRequest user2Request = new CreateUserRequest("testuser2", "testuser2@example.com");
        CreateUserRequest user3Request = new CreateUserRequest("testuser3", "testuser3@gmail.com");

        // Create user 1 via POST /api/users/create
        User savedUser1 = given()
            .contentType("application/json")
            .body(user1Request)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .extract()
            .as(User.class);

        assertNotNull(savedUser1.id);
        assertEquals("testuser1", savedUser1.username);
        assertEquals("testuser1@example.com", savedUser1.email);

        // Create user 2
        User savedUser2 = given()
            .contentType("application/json")
            .body(user2Request)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .extract()
            .as(User.class);

        assertNotNull(savedUser2.id);
        assertEquals("testuser2", savedUser2.username);
        assertEquals("testuser2@example.com", savedUser2.email);

        // Create user 3
        User savedUser3 = given()
            .contentType("application/json")
            .body(user3Request)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .extract()
            .as(User.class);

        assertNotNull(savedUser3.id);
        assertEquals("testuser3", savedUser3.username);
        assertEquals("testuser3@gmail.com", savedUser3.email);

        // Find users by domain "example.com" via GET /api/users/by-domain?domain=example.com
        User[] exampleDomainUsersArray = given()
            .queryParam("domain", "example.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .extract()
            .as(User[].class);

        List<User> exampleDomainUsers = Arrays.asList(exampleDomainUsersArray);
        assertEquals(2, exampleDomainUsers.size());
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.email.equals("testuser1@example.com")));
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.email.equals("testuser2@example.com")));

        // Find users by domain "gmail.com"
        User[] gmailDomainUsersArray = given()
            .queryParam("domain", "gmail.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .extract()
            .as(User[].class);

        List<User> gmailDomainUsers = Arrays.asList(gmailDomainUsersArray);
        assertEquals(1, gmailDomainUsers.size());
        assertEquals("testuser3@gmail.com", gmailDomainUsers.get(0).email);

        // Test with non-existent domain
        User[] nonExistentDomainUsersArray = given()
            .queryParam("domain", "nonexistent.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .extract()
            .as(User[].class);

        List<User> nonExistentDomainUsers = Arrays.asList(nonExistentDomainUsersArray);
        assertEquals(0, nonExistentDomainUsers.size());
    }
}
