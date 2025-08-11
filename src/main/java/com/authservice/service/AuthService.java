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
        Optional<User> userOpt = userRepository.findByUsername(loginDto.getUsername());
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid credentials");
        }
        
        User user = userOpt.get();
        
        if (user.isLocked()) {
            throw new RuntimeException("Account is locked due to multiple failed login attempts");
        }
        
        if (!user.isActive()) {
            throw new RuntimeException("Account is not active");
        }
        
        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            user.incrementLoginAttempts();
            userRepository.save(user);
            throw new RuntimeException("Invalid credentials");
        }
        
        // Successful login - reset attempts
        user.resetLoginAttempts();
        userRepository.save(user);
        
        return jwtService.generateToken(user);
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
