package com.example;

import com.example.model.User;
import com.example.repository.UserRepository;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MicronautSpeedTest {

    @Inject
    private UserRepository userRepository;

    @Test
    void contextLoads() {
        assertNotNull(userRepository);
    }

    @Test
    void testCreateUserAndFindByDomain() {
        // Create test users with different email domains
        User user1 = new User("testuser1", "testuser1@example.com");
        User user2 = new User("testuser2", "testuser2@example.com");
        User user3 = new User("testuser3", "testuser3@gmail.com");
        
        // Save users to the database
        User savedUser1 = userRepository.save(user1);
        User savedUser2 = userRepository.save(user2);
        User savedUser3 = userRepository.save(user3);
        
        // Verify users were created successfully
        assertNotNull(savedUser1.getId());
        assertNotNull(savedUser2.getId());
        assertNotNull(savedUser3.getId());
        assertEquals("testuser1@example.com", savedUser1.getEmail());
        assertEquals("testuser2@example.com", savedUser2.getEmail());
        assertEquals("testuser3@gmail.com", savedUser3.getEmail());
        
        // Find users by domain "example.com"
        List<User> exampleDomainUsers = userRepository.findByEmailDomain("example.com");
        
        // Verify results
        assertEquals(2, exampleDomainUsers.size());
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser1@example.com")));
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser2@example.com")));
        assertFalse(exampleDomainUsers.stream().anyMatch(u -> u.getEmail().equals("testuser3@gmail.com")));
        
        // Find users by domain "gmail.com"
        List<User> gmailDomainUsers = userRepository.findByEmailDomain("gmail.com");
        
        // Verify results
        assertEquals(1, gmailDomainUsers.size());
        assertEquals("testuser3@gmail.com", gmailDomainUsers.get(0).getEmail());
        
        // Test with non-existent domain
        List<User> nonExistentDomainUsers = userRepository.findByEmailDomain("nonexistent.com");
        assertTrue(nonExistentDomainUsers.isEmpty());
        
        // Clean up test data
        userRepository.delete(savedUser1);
        userRepository.delete(savedUser2);
        userRepository.delete(savedUser3);
    }
}
