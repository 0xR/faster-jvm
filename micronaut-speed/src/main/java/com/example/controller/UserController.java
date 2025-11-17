package com.example.controller;

import java.util.List;
import java.util.Optional;
import com.example.dto.request.CreateUserRequest;
import com.example.dto.request.UpdateEmailRequest;
import com.example.dto.response.ErrorResponse;
import com.example.dto.response.UserStats;
import com.example.model.User;
import com.example.repository.UserRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;
import jakarta.validation.Valid;

@Controller("/api/users")
public class UserController {
    
    private final UserRepository userRepository;
    
    @Inject
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    // Get all users (with custom ordering)
    @Get("/ordered")
    public HttpResponse<List<User>> getAllUsersOrdered() {
        List<User> users = userRepository.findAllOrderByCreatedAtDesc();
        return HttpResponse.ok(users);
    }
    
    // Search users by username
    @Get("/search")
    public HttpResponse<List<User>> searchUsersByUsername(@QueryValue String username) {
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(username);
        return HttpResponse.ok(users);
    }
    
    // Get users by email domain
    @Get("/by-domain")
    public HttpResponse<List<User>> getUsersByEmailDomain(@QueryValue String domain) {
        List<User> users = userRepository.findByEmailDomain(domain);
        return HttpResponse.ok(users);
    }
    
    // Create a new user with validation
    @Post("/create")
    public HttpResponse<?> createUser(@Valid @Body CreateUserRequest request) {
        try {
            // Check if username already exists
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return HttpResponse.badRequest()
                    .body(new ErrorResponse("Username already exists"));
            }
            
            // Check if email already exists
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                return HttpResponse.badRequest()
                    .body(new ErrorResponse("Email already exists"));
            }
            
            User newUser = new User(request.getUsername(), request.getEmail());
            User savedUser = userRepository.save(newUser);
            return HttpResponse.status(HttpStatus.CREATED).body(savedUser);
            
        } catch (Exception e) {
            return HttpResponse.serverError()
                .body(new ErrorResponse("Failed to create user: " + e.getMessage()));
        }
    }
    
    // Update user email
    @Put("/{id}/email")
    public HttpResponse<?> updateUserEmail(@PathVariable Long id, @Valid @Body UpdateEmailRequest request) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return HttpResponse.notFound();
        }
        
        // Check if new email already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
            return HttpResponse.badRequest()
                .body(new ErrorResponse("Email already exists"));
        }
        
        User user = userOpt.get();
        user.setEmail(request.getEmail());
        User updatedUser = userRepository.update(user);
        return HttpResponse.ok(updatedUser);
    }
    
    // Get user statistics
    @Get("/stats")
    public HttpResponse<UserStats> getUserStats() {
        long totalUsers = userRepository.count();
        List<User> recentUsers = userRepository.findAllOrderByCreatedAtDesc();
        
        UserStats stats = new UserStats();
        stats.setTotalUsers(totalUsers);
        stats.setRecentUsersCount(Math.min(5, recentUsers.size()));
        
        return HttpResponse.ok(stats);
    }
}
