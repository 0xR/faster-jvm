package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class UserRepositoryTest {

    @Inject
    UserRepository userRepository;

    @BeforeEach
    @Transactional
    void setUp() {
        // Clean up the database before each test
        userRepository.deleteAll();
    }

    @Test
    @Transactional
    void testCreateUserAndFindByDomain() {
        // Create test users with different email domains
        User user1 = new User("testuser1", "testuser1@example.com");
        User user2 = new User("testuser2", "testuser2@example.com");
        User user3 = new User("testuser3", "testuser3@gmail.com");
        
        // Save users to the database
        userRepository.persist(user1);
        userRepository.persist(user2);
        userRepository.persist(user3);
        
        // Verify users were created successfully
        assertNotNull(user1.id);
        assertNotNull(user2.id);
        assertNotNull(user3.id);
        assertEquals("testuser1@example.com", user1.email);
        assertEquals("testuser2@example.com", user2.email);
        assertEquals("testuser3@gmail.com", user3.email);
        
        // Find users by domain "example.com"
        List<User> exampleDomainUsers = userRepository.findByEmailDomain("example.com");
        
        // Verify results
        assertEquals(2, exampleDomainUsers.size());
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.email.equals("testuser1@example.com")));
        assertTrue(exampleDomainUsers.stream().anyMatch(u -> u.email.equals("testuser2@example.com")));
        assertFalse(exampleDomainUsers.stream().anyMatch(u -> u.email.equals("testuser3@gmail.com")));
        
        // Find users by domain "gmail.com"
        List<User> gmailDomainUsers = userRepository.findByEmailDomain("gmail.com");
        
        // Verify results
        assertEquals(1, gmailDomainUsers.size());
        assertEquals("testuser3@gmail.com", gmailDomainUsers.get(0).email);
        
        // Test with non-existent domain
        List<User> nonExistentDomainUsers = userRepository.findByEmailDomain("nonexistent.com");
        assertTrue(nonExistentDomainUsers.isEmpty());
    }
}
