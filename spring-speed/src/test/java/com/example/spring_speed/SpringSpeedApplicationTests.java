package com.example.spring_speed;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SpringSpeedApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void testCreateUserAndFindByDomain() throws Exception {
		// Create test users with different email domains via API
		String user1Json = "{\"username\":\"testuser1\",\"email\":\"testuser1@example.com\"}";
		String user2Json = "{\"username\":\"testuser2\",\"email\":\"testuser2@example.com\"}";
		String user3Json = "{\"username\":\"testuser3\",\"email\":\"testuser3@gmail.com\"}";

		// Create user 1 via POST /api/users/create
		mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(user1Json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNotEmpty())
			.andExpect(jsonPath("$.username").value("testuser1"))
			.andExpect(jsonPath("$.email").value("testuser1@example.com"));

		// Create user 2
		mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(user2Json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNotEmpty())
			.andExpect(jsonPath("$.username").value("testuser2"))
			.andExpect(jsonPath("$.email").value("testuser2@example.com"));

		// Create user 3
		mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(user3Json))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNotEmpty())
			.andExpect(jsonPath("$.username").value("testuser3"))
			.andExpect(jsonPath("$.email").value("testuser3@gmail.com"));

		// Find users by domain "example.com" via GET /api/users/by-domain?domain=example.com
		mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "example.com"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[*].email", containsInAnyOrder(
				"testuser1@example.com",
				"testuser2@example.com"
			)));

		// Find users by domain "gmail.com"
		mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "gmail.com"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].email").value("testuser3@gmail.com"));

		// Test with non-existent domain
		mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "nonexistent.com"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$").isArray())
			.andExpect(jsonPath("$.length()").value(0));
	}

}
