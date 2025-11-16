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

    @Test
    @Transactional
    void testFindByUsernameAndEmail() {
        // Create a test user
        User user = new User("johndoe", "john.doe@example.com");
        userRepository.persist(user);
        
        // Test findByUsername
        assertTrue(userRepository.findByUsername("johndoe").isPresent());
        assertFalse(userRepository.findByUsername("nonexistent").isPresent());
        
        // Test findByEmail
        assertTrue(userRepository.findByEmail("john.doe@example.com").isPresent());
        assertFalse(userRepository.findByEmail("nonexistent@example.com").isPresent());
    }

    @Test
    @Transactional
    void testUsernameContainingIgnoreCase() {
        // Create test users
        User user1 = new User("JohnDoe", "john@example.com");
        User user2 = new User("janedoe", "jane@example.com");
        User user3 = new User("bobsmith", "bob@example.com");
        
        userRepository.persist(user1);
        userRepository.persist(user2);
        userRepository.persist(user3);
        
        // Test case-insensitive search
        List<User> doeUsers = userRepository.findByUsernameContainingIgnoreCase("doe");
        assertEquals(2, doeUsers.size());
        assertTrue(doeUsers.stream().anyMatch(u -> u.username.equals("JohnDoe")));
        assertTrue(doeUsers.stream().anyMatch(u -> u.username.equals("janedoe")));
        
        // Test partial match
        List<User> johnUsers = userRepository.findByUsernameContainingIgnoreCase("john");
        assertEquals(1, johnUsers.size());
        assertEquals("JohnDoe", johnUsers.get(0).username);
    }

    @Test
    @Transactional
    void testFindAllOrderByCreatedAtDesc() {
        // Create users with slight delay to ensure different creation times
        User user1 = new User("user1", "user1@example.com");
        userRepository.persist(user1);
        
        try {
            Thread.sleep(10); // Small delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        User user2 = new User("user2", "user2@example.com");
        userRepository.persist(user2);
        
        try {
            Thread.sleep(10); // Small delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        User user3 = new User("user3", "user3@example.com");
        userRepository.persist(user3);
        
        // Get ordered results
        List<User> orderedUsers = userRepository.findAllOrderByCreatedAtDesc();
        
        // Verify ordering (most recent first)
        assertEquals(3, orderedUsers.size());
        assertEquals("user3", orderedUsers.get(0).username);
        assertEquals("user2", orderedUsers.get(1).username);
        assertEquals("user1", orderedUsers.get(2).username);
    }

    @Test
    @Transactional
    void testBasicCrudOperations() {
        // Test count with empty database
        assertEquals(0, userRepository.count());
        
        // Create and persist a user
        User user = new User("testuser", "test@example.com");
        userRepository.persist(user);
        
        // Verify persistence
        assertNotNull(user.id);
        assertEquals(1, userRepository.count());
        
        // Find by ID
        User foundUser = userRepository.findById(user.id);
        assertNotNull(foundUser);
        assertEquals("testuser", foundUser.username);
        assertEquals("test@example.com", foundUser.email);
        
        // Update user
        foundUser.email = "updated@example.com";
        userRepository.persist(foundUser);
        
        // Verify update
        User updatedUser = userRepository.findById(user.id);
        assertEquals("updated@example.com", updatedUser.email);
        
        // Delete user
        userRepository.delete(updatedUser);
        assertEquals(0, userRepository.count());
    }
}