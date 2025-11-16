package com.example.spring_speed.service;

import com.example.spring_speed.model.User;
import com.example.spring_speed.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Log the current state after auto-initialization
        long userCount = userRepository.count();
        System.out.println("=== Data Initialization Complete ===");
        System.out.println("Total users in database: " + userCount);
        
        if (userCount > 0) {
            System.out.println("Sample users available for testing:");
            userRepository.findAll().forEach(user -> 
                System.out.println("  - " + user.getUsername() + " (" + user.getEmail() + ")")
            );
        }
        
        // Add a few more dynamic users for demonstration
        System.out.println("Adding additional demo users...");
        
        try {
            User dynamicUser1 = new User("runtime_user_1", "runtime1@demo.com");
            User dynamicUser2 = new User("runtime_user_2", "runtime2@demo.com");
            
            userRepository.save(dynamicUser1);
            userRepository.save(dynamicUser2);
            
            System.out.println("Additional demo users created successfully!");
        } catch (Exception e) {
            System.out.println("Note: Some demo users may already exist (this is normal)");
        }
        
        System.out.println("Final user count: " + userRepository.count());
        System.out.println("=== Application Ready ===");
    }
}