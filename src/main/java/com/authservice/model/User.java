package com.authservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    private String username;
    
    @NotBlank
    @Column(nullable = false)
    private String passwordHash;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserState state = UserState.INACTIVE;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType userType = UserType.USER;
    
    @Column(nullable = false)
    private Integer loginAttempts = 0;
    
    @Column
    private LocalDateTime lastLoginAttempt;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Enums
    public enum UserState {
        ACTIVE, INACTIVE, LOCKED, HOLD
    }
    
    public enum UserType {
        ADMIN, USER
    }
    
    // Constructors
    public User() {}
    
    public User(String username, String passwordHash, UserType userType) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.userType = userType;
    }
    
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
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public UserState getState() {
        return state;
    }
    
    public void setState(UserState state) {
        this.state = state;
    }
    
    public UserType getUserType() {
        return userType;
    }
    
    public void setUserType(UserType userType) {
        this.userType = userType;
    }
    
    public Integer getLoginAttempts() {
        return loginAttempts;
    }
    
    public void setLoginAttempts(Integer loginAttempts) {
        this.loginAttempts = loginAttempts;
    }
    
    public LocalDateTime getLastLoginAttempt() {
        return lastLoginAttempt;
    }
    
    public void setLastLoginAttempt(LocalDateTime lastLoginAttempt) {
        this.lastLoginAttempt = lastLoginAttempt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // Business Logic Methods
    public boolean isActive() {
        return state == UserState.ACTIVE;
    }
    
    public boolean isLocked() {
        return state == UserState.LOCKED;
    }
    
    public boolean isAdmin() {
        return userType == UserType.ADMIN;
    }
    
    public boolean canAccessUI() {
        return isAdmin();
    }
    
    public void incrementLoginAttempts() {
        this.loginAttempts++;
        this.lastLoginAttempt = LocalDateTime.now();
        if (this.loginAttempts >= 3) {
            this.state = UserState.LOCKED;
        }
    }
    
    public void resetLoginAttempts() {
        this.loginAttempts = 0;
        this.lastLoginAttempt = null;
    }
    
    public void unlockAccount() {
        this.state = UserState.ACTIVE;
        this.loginAttempts = 0;
        this.lastLoginAttempt = null;
    }
    
    public void activateAccount() {
        this.state = UserState.ACTIVE;
    }
} 