package irenly.carhub.domain.model;

import java.time.Instant;

public class User {
    private Long id;
    private String email;
    private String passwordHash;
    private String fullName;
    private Role role;
    private Instant createdAt;

    public User(Long id, String email, String passwordHash, String fullName, Role role, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public Instant getCreatedAt() { return createdAt; }
    
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}


