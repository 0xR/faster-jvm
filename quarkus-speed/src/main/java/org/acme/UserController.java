package org.acme;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserController {
    
    @Inject
    UserRepository userRepository;
    
    // Get all users (with custom ordering)
    @GET
    @Path("/ordered")
    public Response getAllUsersOrdered() {
        List<User> users = userRepository.findAllOrderByCreatedAtDesc();
        return Response.ok(users).build();
    }
    
    // Search users by username
    @GET
    @Path("/search")
    public Response searchUsersByUsername(@QueryParam("username") String username) {
        if (username == null || username.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse("Username parameter is required"))
                .build();
        }
        List<User> users = userRepository.findByUsernameContainingIgnoreCase(username);
        return Response.ok(users).build();
    }
    
    // Get users by email domain
    @GET
    @Path("/by-domain")
    public Response getUsersByEmailDomain(@QueryParam("domain") String domain) {
        if (domain == null || domain.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse("Domain parameter is required"))
                .build();
        }
        List<User> users = userRepository.findByEmailDomain(domain);
        return Response.ok(users).build();
    }
    
    // Create a new user with validation
    @POST
    @Path("/create")
    @Transactional
    public Response createUser(CreateUserRequest request) {
        try {
            // Validation
            if (request == null || request.getUsername() == null || request.getEmail() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Username and email are required"))
                    .build();
            }
            
            // Check if username already exists
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Username already exists"))
                    .build();
            }
            
            // Check if email already exists
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Email already exists"))
                    .build();
            }
            
            User newUser = new User(request.getUsername(), request.getEmail());
            userRepository.persist(newUser);
            
            return Response.created(URI.create("/api/users/" + newUser.id))
                .entity(newUser)
                .build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Failed to create user: " + e.getMessage()))
                .build();
        }
    }
    
    // Update user email
    @PUT
    @Path("/{id}/email")
    @Transactional
    public Response updateUserEmail(@PathParam("id") Long id, UpdateEmailRequest request) {
        if (request == null || request.getEmail() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse("Email is required"))
                .build();
        }
        
        Optional<User> userOpt = userRepository.findByIdOptional(id);
        if (userOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        // Check if new email already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent() && !existingUser.get().id.equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse("Email already exists"))
                .build();
        }
        
        User user = userOpt.get();
        user.email = request.getEmail();
        userRepository.persist(user);
        
        return Response.ok(user).build();
    }
    
    // Get user statistics
    @GET
    @Path("/stats")
    public Response getUserStats() {
        long totalUsers = userRepository.count();
        List<User> recentUsers = userRepository.findAllOrderByCreatedAtDesc();
        
        UserStats stats = new UserStats();
        stats.setTotalUsers(totalUsers);
        stats.setRecentUsersCount(Math.min(5, recentUsers.size()));
        
        return Response.ok(stats).build();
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
        
        public ErrorResponse() {}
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