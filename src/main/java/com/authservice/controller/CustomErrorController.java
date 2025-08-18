package com.authservice.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        
        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            
            switch (statusCode) {
                case 404:
                    model.addAttribute("errorCode", "404");
                    model.addAttribute("errorTitle", "Page Not Found");
                    model.addAttribute("errorMessage", "The page you're looking for doesn't exist.");
                    model.addAttribute("troubleshooting", "Please check the URL or navigate to a valid page.");
                    model.addAttribute("backUrl", "/");
                    model.addAttribute("backText", "Go Home");
                    break;
                    
                case 403:
                    model.addAttribute("errorCode", "403");
                    model.addAttribute("errorTitle", "Access Forbidden");
                    model.addAttribute("errorMessage", "You don't have permission to access this resource.");
                    model.addAttribute("troubleshooting", "Please ensure you have the required role/permissions or contact your administrator.");
                    model.addAttribute("backUrl", "/login");
                    model.addAttribute("backText", "Back to Login");
                    break;
                    
                case 401:
                    model.addAttribute("errorCode", "401");
                    model.addAttribute("errorTitle", "Unauthorized");
                    model.addAttribute("errorMessage", "You need to be authenticated to access this resource.");
                    model.addAttribute("troubleshooting", "Please log in with valid credentials.");
                    model.addAttribute("backUrl", "/login");
                    model.addAttribute("backText", "Go to Login");
                    break;
                    
                case 500:
                    model.addAttribute("errorCode", "500");
                    model.addAttribute("errorTitle", "Internal Server Error");
                    model.addAttribute("errorMessage", "Something went wrong on our end.");
                    model.addAttribute("troubleshooting", "Please try again later or contact support if the problem continues.");
                    model.addAttribute("backUrl", "/");
                    model.addAttribute("backText", "Go Home");
                    break;
                    
                default:
                    model.addAttribute("errorCode", statusCode);
                    model.addAttribute("errorTitle", "Error");
                    model.addAttribute("errorMessage", message != null ? message.toString() : "An unexpected error occurred.");
                    model.addAttribute("troubleshooting", "Please try refreshing the page or contact support if the problem persists.");
                    model.addAttribute("backUrl", "/");
                    model.addAttribute("backText", "Go Home");
                    break;
            }
        } else {
            model.addAttribute("errorCode", "Unknown");
            model.addAttribute("errorTitle", "Error");
            model.addAttribute("errorMessage", "An unexpected error occurred.");
            model.addAttribute("troubleshooting", "Please try refreshing the page or contact support if the problem persists.");
            model.addAttribute("backUrl", "/");
            model.addAttribute("backText", "Go Home");
        }
        
        model.addAttribute("requestPath", path != null ? path.toString() : "Unknown");
        
        return "error";
    }
}
