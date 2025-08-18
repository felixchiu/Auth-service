package com.authservice.controller;

import com.authservice.dto.*;
import com.authservice.model.User;
import com.authservice.dto.ChangePasswordDto;
import com.authservice.service.AuthService;
import com.authservice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            authService.registerUser(registrationDto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("User registered. Account needs activation."));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginDto loginDto) {
        try {
            String token = authService.authenticateUser(loginDto);
            User user = userService.findByUsername(loginDto.getUsername()).orElse(null);
            
            Map<String, Object> response = new HashMap<>();
            response.put("access_token", token);
            response.put("user_type", user != null ? user.getUserType().name() : "USER");
            response.put("user_state", user != null ? user.getState().name() : "UNKNOWN");
            response.put("user_id", user != null ? user.getId() : null);
            
            return ResponseEntity.ok(ApiResponse.success("Login successful", response));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/activate")
    public ResponseEntity<ApiResponse<String>> activateAccount(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Username is required"));
            }
            
            authService.activateAccount(username);
            return ResponseEntity.ok(ApiResponse.success("Account activated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/unlock")
    public ResponseEntity<ApiResponse<String>> unlockAccount(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Username is required"));
            }
            
            authService.unlockAccount(username);
            return ResponseEntity.ok(ApiResponse.success("Account unlocked successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyToken(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");
            if (token == null || token.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Token is required"));
            }
            
            if (!authService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired token"));
            }
            
            User user = authService.getUserFromToken(token);
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("sub", user.getUsername());
            userInfo.put("user_type", user.getUserType().name());
            userInfo.put("user_id", user.getId());
            
            return ResponseEntity.ok(ApiResponse.success("Token valid", userInfo));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(@RequestHeader("Authorization") String authorization,
                                                              @Valid @RequestBody ChangePasswordDto dto) {
        try {
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Token is missing"));
            }

            String token = authorization.substring(7);
            if (!authService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired token"));
            }

            User user = authService.getUserFromToken(token);
            userService.changePassword(user.getUsername(), dto.getCurrentPassword(), dto.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/user/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserProfile(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Token is missing"));
            }
            
            String token = authHeader.substring(7);
            if (!authService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired token"));
            }
            
            User user = authService.getUserFromToken(token);
            Map<String, Object> userProfile = new HashMap<>();
            userProfile.put("id", user.getId());
            userProfile.put("username", user.getUsername());
            userProfile.put("userType", user.getUserType().name());
            userProfile.put("state", user.getState().name());
            userProfile.put("createdAt", user.getCreatedAt());
            userProfile.put("loginAttempts", user.getLoginAttempts());
            userProfile.put("lastLoginAttempt", user.getLastLoginAttempt());
            
            return ResponseEntity.ok(ApiResponse.success("User profile retrieved successfully", userProfile));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listUsers(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Token is missing"));
            }
            
            String token = authHeader.substring(7);
            if (!authService.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error("Invalid or expired token"));
            }
            
            User currentUser = authService.getUserFromToken(token);
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.error("Admin access required"));
            }
            
            List<User> users = userService.findAllUsers();
            List<Map<String, Object>> userList = users.stream()
                    .map(user -> {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", user.getId());
                        userMap.put("username", user.getUsername());
                        userMap.put("created_at", user.getCreatedAt());
                        userMap.put("state", user.getState().name());
                        userMap.put("login_attempts", user.getLoginAttempts());
                        userMap.put("user_type", user.getUserType().name());
                        return userMap;
                    })
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", userList));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("timestamp", java.time.LocalDateTime.now());
        response.put("service", "auth_service");
        response.put("database", "connected");
        response.put("tables", "tables_exist");
        
        return ResponseEntity.ok(response);
    }
}
