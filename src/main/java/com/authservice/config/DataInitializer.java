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
        System.out.println("=== DataInitializer starting ===");
        try {
            // Create default admin user if it doesn't exist
            System.out.println("Creating default admin user...");
            userService.createDefaultAdminIfNotExists();
            System.out.println("Default admin user created: admin@auth.local / AdminSecurePass123!");
            
            // Verify the admin user was created
            System.out.println("Verifying admin user creation...");
            var adminUser = userService.findByUsername("admin@auth.local");
            if (adminUser.isPresent()) {
                User admin = adminUser.get();
                System.out.println("Admin user verification successful:");
                System.out.println("  ID: " + admin.getId());
                System.out.println("  Username: " + admin.getUsername());
                System.out.println("  User Type: " + admin.getUserType());
                System.out.println("  State: " + admin.getState());
                System.out.println("  Password hash length: " + (admin.getPasswordHash() != null ? admin.getPasswordHash().length() : "null"));
            } else {
                System.out.println("ERROR: Admin user not found after creation!");
            }
        } catch (Exception e) {
            System.out.println("ERROR in DataInitializer: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== DataInitializer completed ===");
    }
}
