package com.example.spring_speed;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import com.example.spring_speed.dto.request.CreateUserRequest;
import com.example.spring_speed.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SpringUserTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void testCreateUserAndFindByDomain() throws Exception {
		// Create test users with different email domains via API
		CreateUserRequest user1Request = new CreateUserRequest("testuser1", "testuser1@example.com");
		CreateUserRequest user2Request = new CreateUserRequest("testuser2", "testuser2@example.com");
		CreateUserRequest user3Request = new CreateUserRequest("testuser3", "testuser3@gmail.com");

		// Create user 1 via POST /api/users/create
		MvcResult result1 = mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user1Request)))
			.andExpect(status().isCreated())
			.andReturn();

		User savedUser1 = objectMapper.readValue(result1.getResponse().getContentAsString(), User.class);
		assertNotNull(savedUser1.getId());
		assertEquals("testuser1", savedUser1.getUsername());
		assertEquals("testuser1@example.com", savedUser1.getEmail());

		// Create user 2
		MvcResult result2 = mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user2Request)))
			.andExpect(status().isCreated())
			.andReturn();

		User savedUser2 = objectMapper.readValue(result2.getResponse().getContentAsString(), User.class);
		assertNotNull(savedUser2.getId());
		assertEquals("testuser2", savedUser2.getUsername());
		assertEquals("testuser2@example.com", savedUser2.getEmail());

		// Create user 3
		MvcResult result3 = mockMvc.perform(post("/api/users/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(user3Request)))
			.andExpect(status().isCreated())
			.andReturn();

		User savedUser3 = objectMapper.readValue(result3.getResponse().getContentAsString(), User.class);
		assertNotNull(savedUser3.getId());
		assertEquals("testuser3", savedUser3.getUsername());
		assertEquals("testuser3@gmail.com", savedUser3.getEmail());

		// Find users by domain "example.com" via GET /api/users/by-domain?domain=example.com
		MvcResult domainResult1 = mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "example.com"))
			.andExpect(status().isOk())
			.andReturn();

		List<User> exampleDomainUsers = objectMapper.readValue(
			domainResult1.getResponse().getContentAsString(),
			new TypeReference<List<User>>() {
			}
		);
		assertEquals(2, exampleDomainUsers.size());
		assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser1@example.com")));
		assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser2@example.com")));

		// Find users by domain "gmail.com"
		MvcResult domainResult2 = mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "gmail.com"))
			.andExpect(status().isOk())
			.andReturn();

		List<User> gmailDomainUsers = objectMapper.readValue(
			domainResult2.getResponse().getContentAsString(),
			new TypeReference<List<User>>() {
			}
		);
		assertEquals(1, gmailDomainUsers.size());
		assertEquals("testuser3@gmail.com", gmailDomainUsers.get(0).getEmail());

		// Test with non-existent domain
		MvcResult domainResult3 = mockMvc.perform(get("/api/users/by-domain")
				.param("domain", "nonexistent.com"))
			.andExpect(status().isOk())
			.andReturn();

		List<User> nonExistentDomainUsers = objectMapper.readValue(
			domainResult3.getResponse().getContentAsString(),
			new TypeReference<List<User>>() {
			}
		);
		assertEquals(0, nonExistentDomainUsers.size());
	}

}
