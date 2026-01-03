package com.example.repository;

import com.example.model.User;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.CrudRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Optional;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface UserRepository extends CrudRepository<@Valid User, @NotNull Long> {
    
    // Find user by username
    Optional<User> findByUsername(String username);
    
    // Find user by email
    Optional<User> findByEmail(String email);
    
    // Find users by username containing (case-insensitive search)
    @Query("SELECT * FROM users WHERE LOWER(username) LIKE LOWER(CONCAT('%', :username, '%'))")
    List<User> findByUsernameContainingIgnoreCase(@NotNull String username);
    
    // Find users by email domain
    @Query("SELECT * FROM users WHERE email LIKE CONCAT('%@', :domain)")
    List<User> findByEmailDomain(@NotNull String domain);
    
    // Get all users ordered by creation date
    @Query("SELECT * FROM users ORDER BY created_at DESC")
    List<User> findAllOrderByCreatedAtDesc();
}