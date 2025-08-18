package com.authservice.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {
    
    @GetMapping("/auth")
    public Map<String, Object> testAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = new HashMap<>();
        
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            result.put("authenticated", true);
            result.put("username", auth.getName());
            result.put("authorities", auth.getAuthorities());
        } else {
            result.put("authenticated", false);
            result.put("message", "Not authenticated");
        }
        
        return result;
    }
    
    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        Map<String, String> result = new HashMap<>();
        result.put("message", "This is a public endpoint");
        return result;
    }
}
