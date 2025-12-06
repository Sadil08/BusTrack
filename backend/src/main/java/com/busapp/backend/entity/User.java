package com.busapp.backend.entity;

import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;
import com.busapp.backend.entity.UserType;
import com.busapp.backend.entity.Role;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;  // Hash in service layer

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserType type;

    @ElementCollection
    private List<String> preferredRoutes = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "users_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roles = new ArrayList<>();


    public User() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserType getType() {
        return type;
    }

    public void setType(UserType type) {
        this.type = type;
    }

    public List<String> getPreferredRoutes() {
        return preferredRoutes;
    }

    public void setPreferredRoutes(List<String> preferredRoutes) {
        this.preferredRoutes = preferredRoutes;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }
}

