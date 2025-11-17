package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class UserRepositoryTest {

    @Inject
    UserRepository userRepository;

    @Test
    void testCreateUserAndFindByDomain() {
        // Create test users with different email domains via API
        String user1Json = "{\"username\":\"testuser1\",\"email\":\"testuser1@example.com\"}";
        String user2Json = "{\"username\":\"testuser2\",\"email\":\"testuser2@example.com\"}";
        String user3Json = "{\"username\":\"testuser3\",\"email\":\"testuser3@gmail.com\"}";

        // Create user 1 via POST /api/users/create
        given()
            .contentType("application/json")
            .body(user1Json)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("username", equalTo("testuser1"))
            .body("email", equalTo("testuser1@example.com"));

        // Create user 2
        given()
            .contentType("application/json")
            .body(user2Json)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("username", equalTo("testuser2"))
            .body("email", equalTo("testuser2@example.com"));

        // Create user 3
        given()
            .contentType("application/json")
            .body(user3Json)
        .when()
            .post("/api/users/create")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("username", equalTo("testuser3"))
            .body("email", equalTo("testuser3@gmail.com"));

        // Find users by domain "example.com" via GET /api/users/by-domain?domain=example.com
        given()
            .queryParam("domain", "example.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .body("$", hasSize(2))
            .body("email", containsInAnyOrder(
                "testuser1@example.com",
                "testuser2@example.com"
            ));

        // Find users by domain "gmail.com"
        given()
            .queryParam("domain", "gmail.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("email[0]", equalTo("testuser3@gmail.com"));

        // Test with non-existent domain
        given()
            .queryParam("domain", "nonexistent.com")
        .when()
            .get("/api/users/by-domain")
        .then()
            .statusCode(200)
            .body("$", hasSize(0));
    }
}
