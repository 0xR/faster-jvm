package com.example.spring_speed.controller;

import com.example.spring_speed.model.User;
import com.example.spring_speed.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // Allow CORS for frontend development
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    // Get all users (with custom ordering)
    @GetMapping("/ordered")
    public ResponseEntity<List<User>> getAllUsersOrdered() {
        List<User> users = userRepository.findAllOrderByCreatedAtDesc();
        return ResponseEntity.ok(users);
    }
    
    // Search users by username
    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsersByUsername(@RequestParam String username) {
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(username);
        return ResponseEntity.ok(users);
    }
    
    // Get users by email domain
    @GetMapping("/by-domain")
    public ResponseEntity<List<User>> getUsersByEmailDomain(@RequestParam String domain) {
        List<User> users = userRepository.findByEmailDomain(domain);
        return ResponseEntity.ok(users);
    }
    
    // Create a new user with validation
    @PostMapping("/create")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest request) {
        try {
            // Check if username already exists
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Username already exists"));
            }
            
            // Check if email already exists
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Email already exists"));
            }
            
            User newUser = new User(request.getUsername(), request.getEmail());
            User savedUser = userRepository.save(newUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Failed to create user: " + e.getMessage()));
        }
    }
    
    // Update user email
    @PutMapping("/{id}/email")
    public ResponseEntity<?> updateUserEmail(@PathVariable Long id, @RequestBody UpdateEmailRequest request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        // Check if new email already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse("Email already exists"));
        }
        
        User user = userOpt.get();
        user.setEmail(request.getEmail());
        User updatedUser = userRepository.save(user);
        return ResponseEntity.ok(updatedUser);
    }
    
    // Get user statistics
    @GetMapping("/stats")
    public ResponseEntity<UserStats> getUserStats() {
        long totalUsers = userRepository.count();
        List<User> recentUsers = userRepository.findAllOrderByCreatedAtDesc();
        
        UserStats stats = new UserStats();
        stats.setTotalUsers(totalUsers);
        stats.setRecentUsersCount(Math.min(5, recentUsers.size()));
        
        return ResponseEntity.ok(stats);
    }
    
    // DTOs for request/response
    public static class CreateUserRequest {
        private String username;
        private String email;
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    
    public static class UpdateEmailRequest {
        private String email;
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    
    public static class ErrorResponse {
        private String error;
        
        public ErrorResponse(String error) { this.error = error; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
    
    public static class UserStats {
        private long totalUsers;
        private int recentUsersCount;
        
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        public int getRecentUsersCount() { return recentUsersCount; }
        public void setRecentUsersCount(int recentUsersCount) { this.recentUsersCount = recentUsersCount; }
    }
}