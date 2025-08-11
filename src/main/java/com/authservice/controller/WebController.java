package com.authservice.controller;

import com.authservice.dto.UserRegistrationDto;
import com.authservice.model.User;
import com.authservice.service.AuthService;
import com.authservice.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String loginPage(HttpSession session) {
        if (session.getAttribute("username") != null) {
            User user = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
            if (user != null && user.isAdmin()) {
                return "redirect:/admin/users";
            } else {
                return "redirect:/api-info";
            }
        }
        return "login";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String username, 
                       @RequestParam String password, 
                       HttpSession session, 
                       RedirectAttributes redirectAttributes) {
        try {
            String token = authService.authenticateUser(new com.authservice.dto.LoginDto(username, password));
            User user = userService.findByUsername(username).orElse(null);
            
            if (user != null) {
                session.setAttribute("username", username);
                session.setAttribute("user_id", user.getId());
                session.setAttribute("user_type", user.getUserType().name());
                
                if (user.isAdmin()) {
                    return "redirect:/admin/users";
                } else {
                    redirectAttributes.addFlashAttribute("info", "API access only. Use JWT tokens for authentication.");
                    return "redirect:/api-info";
                }
            }
            
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
    
    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute UserRegistrationDto userRegistrationDto,
                          BindingResult result,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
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
    public String adminUsers(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        List<User> users = userService.findAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("username", session.getAttribute("username"));
        return "users";
    }
    
    @PostMapping("/admin/delete-user/{userId}")
    public String deleteUser(@PathVariable Long userId, 
                           HttpSession session, 
                           RedirectAttributes redirectAttributes) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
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
    public String activatePage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        return "activate";
    }
    
    @PostMapping("/activate")
    public String activate(@RequestParam String username, 
                          HttpSession session, 
                          RedirectAttributes redirectAttributes) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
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
    public String unlockPage(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
        if (currentUser == null || !currentUser.isAdmin()) {
            return "redirect:/login";
        }
        
        return "unlock";
    }
    
    @PostMapping("/unlock")
    public String unlock(@RequestParam String username, 
                        HttpSession session, 
                        RedirectAttributes redirectAttributes) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        User currentUser = userService.findByUsername((String) session.getAttribute("username")).orElse(null);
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
    public String apiInfo(HttpSession session) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        
        return "api_info";
    }
}
