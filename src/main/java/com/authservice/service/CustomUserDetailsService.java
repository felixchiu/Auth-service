package com.authservice.service;

import com.authservice.model.User;
import com.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("=== CustomUserDetailsService.loadUserByUsername called with: " + username + " ===");
        System.out.println("Thread: " + Thread.currentThread().getName());
        
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> {
                        System.out.println("User not found in database: " + username);
                        return new UsernameNotFoundException("User not found: " + username);
                    });
            
            System.out.println("Found user: " + user.getUsername());
            System.out.println("User state: " + user.getState());
            System.out.println("User type: " + user.getUserType());
            System.out.println("User active: " + user.isActive());
            System.out.println("User locked: " + user.isLocked());
            System.out.println("User password hash length: " + (user.getPasswordHash() != null ? user.getPasswordHash().length() : "null"));
            
            String role = "ROLE_" + user.getUserType().name();
            System.out.println("Assigning role: " + role);
            
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPasswordHash())
                    .disabled(!user.isActive())
                    .accountExpired(false)
                    .accountLocked(user.isLocked())
                    .credentialsExpired(false)
                    .authorities(role)
                    .build();
            
            System.out.println("Created UserDetails with authorities: " + userDetails.getAuthorities());
            System.out.println("=== End CustomUserDetailsService.loadUserByUsername ===");
            
            return userDetails;
        } catch (Exception e) {
            System.out.println("ERROR in CustomUserDetailsService: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
