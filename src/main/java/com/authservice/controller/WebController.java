package com.authservice.controller;

import com.authservice.dto.UserRegistrationDto;
import com.authservice.model.User;
import com.authservice.service.AuthService;
import com.authservice.service.UserService;
import com.authservice.dto.ChangePasswordDto;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
public class WebController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String loginPage(Principal principal) {
        if (principal != null) {
            User user = userService.findByUsername(principal.getName()).orElse(null);
            if (user != null && user.isAdmin()) {
                return "redirect:/admin/users";
            } else {
                return "redirect:/api-info";
            }
        }
        return "login";
    }
    
    // Spring Security handles POST /login
    
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }
    
    @GetMapping("/register")
    public String registerPage(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute UserRegistrationDto userRegistrationDto,
                          BindingResult result,
                          Principal principal,
                          RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            return "register";
        }
        
        try {
            authService.registerUser(userRegistrationDto);
            redirectAttributes.addFlashAttribute("success", "User registered successfully. Account needs activation.");
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }
    
    @GetMapping("/admin/users")
    public String adminUsers(Principal principal, Model model) {
        try {
            if (principal == null) {
                return "redirect:/login";
            }
            
            User currentUser = userService.findByUsername(principal.getName()).orElse(null);
            if (currentUser == null || !currentUser.isAdmin()) {
                return "redirect:/login";
            }
            
            List<User> users = userService.findAllUsers();
            model.addAttribute("users", users);
            model.addAttribute("username", principal.getName());
            
            // Add debug information
            model.addAttribute("debugInfo", String.format("Found %d users for admin %s", users.size(), principal.getName()));
            
            return "users";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load users: " + e.getMessage());
            model.addAttribute("users", java.util.Collections.emptyList());
            model.addAttribute("username", principal != null ? principal.getName() : "Unknown");
            model.addAttribute("debugInfo", "Error occurred: " + e.getMessage());
            return "users";
        }
    }
    
    @PostMapping("/admin/delete-user/{userId}")
    public String deleteUser(@PathVariable Long userId, 
                           Principal principal, 
                           RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        if (userId.equals(currentUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete yourself.");
            return "redirect:/admin/users";
        }
        
        try {
            userService.deleteUser(userId);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete user: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }
    
    @GetMapping("/activate")
    public String activatePage(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        return "activate";
    }
    
    @PostMapping("/activate")
    public String activate(@RequestParam String username, 
                          Principal principal, 
                          RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        try {
            authService.activateAccount(username);
            redirectAttributes.addFlashAttribute("success", "Account activated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/users";
    }
    
    @GetMapping("/unlock")
    public String unlockPage(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        return "unlock";
    }
    
    @PostMapping("/unlock")
    public String unlock(@RequestParam String username, 
                        Principal principal, 
                        RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername(principal.getName()).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        try {
            authService.unlockAccount(username);
            redirectAttributes.addFlashAttribute("success", "Account unlocked successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/users";
    }
    
    @GetMapping("/api-info")
    public String apiInfo(Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        
        return "api_info";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(Principal principal, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        return "change_password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute ChangePasswordDto changePasswordDto,
                                 BindingResult result,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        if (principal == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "change_password";
        }

        try {
            userService.changePassword(principal.getName(), changePasswordDto.getCurrentPassword(), changePasswordDto.getNewPassword());
            redirectAttributes.addFlashAttribute("success", "Password changed successfully.");
            return "redirect:/admin/users";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/change-password";
        }
    }
}
