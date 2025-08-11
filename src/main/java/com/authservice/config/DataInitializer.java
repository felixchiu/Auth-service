package com.authservice.config;

import com.authservice.model.User;
import com.authservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if it doesn't exist
        userService.createDefaultAdminIfNotExists();
        System.out.println("Default admin user created: admin@auth.local / AdminSecurePass123!");
    }
}
