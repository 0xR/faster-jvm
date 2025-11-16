package org.acme;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {
    
    // Find user by username
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(find("username", username).firstResult());
    }
    
    // Find user by email
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(find("email", email).firstResult());
    }
    
    // Find users by username containing (case-insensitive search)
    public List<User> findByUsernameContainingIgnoreCase(String username) {
        return list("lower(username) like lower(?1)", "%" + username + "%");
    }
    
    // Find users by email domain
    public List<User> findByEmailDomain(String domain) {
        return list("email like ?1", "%@" + domain);
    }
    
    // Get all users ordered by creation date (descending)
    public List<User> findAllOrderByCreatedAtDesc() {
        return list("order by createdAt desc");
    }
}