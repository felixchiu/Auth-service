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
        if (!userRepository.existsByUsername("admin@auth.local")) {
            User adminUser = new User();
            adminUser.setUsername("admin@auth.local");
            adminUser.setPasswordHash(passwordEncoder.encode("AdminSecurePass123!"));
            adminUser.setUserType(User.UserType.ADMIN);
            adminUser.setState(User.UserState.ACTIVE);
            userRepository.save(adminUser);
        }
    }
}
