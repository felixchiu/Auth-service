package com.authservice.service;

import com.authservice.model.User;
import com.authservice.dto.LoginDto;
import com.authservice.dto.UserRegistrationDto;
import com.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtService jwtService;
    
    public String authenticateUser(LoginDto loginDto) {
        System.out.println("=== AuthService.authenticateUser ===");
        System.out.println("Username: " + loginDto.getUsername());
        System.out.println("Password length: " + loginDto.getPassword().length());
        
        Optional<User> userOpt = userRepository.findByUsername(loginDto.getUsername());
        
        if (userOpt.isEmpty()) {
            System.out.println("User not found in database");
            throw new RuntimeException("Invalid credentials");
        }
        
        User user = userOpt.get();
        System.out.println("User found in database:");
        System.out.println("  Username: " + user.getUsername());
        System.out.println("  State: " + user.getState());
        System.out.println("  User Type: " + user.getUserType());
        System.out.println("  Password hash: " + (user.getPasswordHash() != null ? user.getPasswordHash().substring(0, Math.min(20, user.getPasswordHash().length())) + "..." : "null"));
        
        if (user.isLocked()) {
            System.out.println("Account is locked");
            throw new RuntimeException("Account is locked due to multiple failed login attempts");
        }
        
        if (!user.isActive()) {
            System.out.println("Account is not active");
            throw new RuntimeException("Account is not active");
        }
        
        System.out.println("Checking password...");
        boolean passwordMatches = passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash());
        System.out.println("Password matches: " + passwordMatches);
        
        if (!passwordMatches) {
            System.out.println("Password does not match, incrementing login attempts");
            user.incrementLoginAttempts();
            userRepository.save(user);
            throw new RuntimeException("Invalid credentials");
        }
        
        // Successful login - reset attempts
        System.out.println("Password matches, resetting login attempts");
        user.resetLoginAttempts();
        userRepository.save(user);
        
        System.out.println("Generating JWT token...");
        String token = jwtService.generateToken(user);
        System.out.println("JWT token generated successfully");
        System.out.println("=== End AuthService.authenticateUser ===");
        
        return token;
    }
    
    public User registerUser(UserRegistrationDto registrationDto) {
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
    
    public void activateAccount(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getState() == User.UserState.INACTIVE) {
                user.activateAccount();
                userRepository.save(user);
            } else {
                throw new RuntimeException("Account already active");
            }
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    public void unlockAccount(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.isLocked()) {
                user.unlockAccount();
                userRepository.save(user);
            } else {
                throw new RuntimeException("Account not locked");
            }
        } else {
            throw new RuntimeException("User not found");
        }
    }
    
    public boolean validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            return userRepository.findByUsername(username).isPresent();
        } catch (Exception e) {
            return false;
        }
    }
    
    public User getUserFromToken(String token) {
        String username = jwtService.extractUsername(token);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
