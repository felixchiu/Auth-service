package com.authservice.service;

import com.authservice.model.User;
import com.authservice.repository.UserRepository;
import com.authservice.dto.UserRegistrationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public User createUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("User already exists");
        }
        
        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(registrationDto.getPassword()));
        user.setUserType(User.UserType.valueOf(registrationDto.getUserType()));
        user.setState(User.UserState.INACTIVE);
        
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }
    
    public User saveUser(User user) {
        return userRepository.save(user);
    }
    
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
    
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    public void createDefaultAdminIfNotExists() {
        System.out.println("=== Creating default admin user ===");
        System.out.println("Checking if admin@auth.local exists...");
        
        try {
            boolean exists = userRepository.existsByUsername("admin@auth.local");
            System.out.println("User exists check result: " + exists);
            
            if (!exists) {
                System.out.println("Admin user does not exist, creating...");
                User adminUser = new User();
                adminUser.setUsername("admin@auth.local");
                String rawPassword = "AdminSecurePass123!";
                String encodedPassword = passwordEncoder.encode(rawPassword);
                adminUser.setPasswordHash(encodedPassword);
                adminUser.setUserType(User.UserType.ADMIN);
                adminUser.setState(User.UserState.ACTIVE);
                
                System.out.println("Admin user details:");
                System.out.println("  Username: " + adminUser.getUsername());
                System.out.println("  User Type: " + adminUser.getUserType());
                System.out.println("  State: " + adminUser.getState());
                System.out.println("  Password hash length: " + adminUser.getPasswordHash().length());
                
                // Test password verification
                boolean passwordMatches = passwordEncoder.matches(rawPassword, encodedPassword);
                System.out.println("  Password verification test: " + passwordMatches);
                
                User savedUser = userRepository.save(adminUser);
                System.out.println("Admin user saved with ID: " + savedUser.getId());
                
                // Verify the user was actually saved
                var savedUserCheck = userRepository.findByUsername("admin@auth.local");
                if (savedUserCheck.isPresent()) {
                    System.out.println("  Verification: User found in database after save");
                } else {
                    System.out.println("  ERROR: User not found in database after save!");
                }
            } else {
                System.out.println("Admin user already exists");
                User existingAdmin = userRepository.findByUsername("admin@auth.local").orElse(null);
                if (existingAdmin != null) {
                    System.out.println("Existing admin details:");
                    System.out.println("  ID: " + existingAdmin.getId());
                    System.out.println("  Username: " + existingAdmin.getUsername());
                    System.out.println("  User Type: " + existingAdmin.getUserType());
                    System.out.println("  State: " + existingAdmin.getState());
                    System.out.println("  Password hash length: " + (existingAdmin.getPasswordHash() != null ? existingAdmin.getPasswordHash().length() : "null"));
                    
                    // Test password verification for existing admin
                    String testPassword = "AdminSecurePass123!";
                    boolean passwordMatches = passwordEncoder.matches(testPassword, existingAdmin.getPasswordHash());
                    System.out.println("  Password verification test: " + passwordMatches);
                }
            }
        } catch (Exception e) {
            System.out.println("ERROR in createDefaultAdminIfNotExists: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== End creating default admin user ===");
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new RuntimeException("Current password is incorrect");
        }

        if (newPassword == null || newPassword.length() < 12) {
            throw new RuntimeException("New password must be at least 12 characters long");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.resetLoginAttempts();
        userRepository.save(user);
    }
}
