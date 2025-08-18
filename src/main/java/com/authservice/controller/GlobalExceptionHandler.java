package com.authservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Access Denied");
        errorResponse.put("message", "You don't have permission to access this resource");
        errorResponse.put("status", HttpStatus.FORBIDDEN.value());
        errorResponse.put("path", request.getDescription(false));
        errorResponse.put("timestamp", java.time.LocalDateTime.now());
        errorResponse.put("troubleshooting", "Please ensure you have the required role/permissions or contact your administrator");
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(AuthenticationException ex, WebRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Authentication Failed");
        errorResponse.put("message", ex.getMessage());
        errorResponse.put("status", HttpStatus.UNAUTHORIZED.value());
        errorResponse.put("path", request.getDescription(false));
        errorResponse.put("timestamp", java.time.LocalDateTime.now());
        errorResponse.put("troubleshooting", "Please check your credentials and try again, or contact support if the issue persists");
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex, WebRequest request) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Internal Server Error");
        errorResponse.put("message", "An unexpected error occurred");
        errorResponse.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        errorResponse.put("path", request.getDescription(false));
        errorResponse.put("timestamp", java.time.LocalDateTime.now());
        errorResponse.put("troubleshooting", "Please try again later or contact support if the problem continues");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    // For web requests (non-API), return error pages
    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDeniedExceptionWeb(AccessDeniedException ex, WebRequest request) {
        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorCode", "403");
        modelAndView.addObject("errorTitle", "Access Denied");
        modelAndView.addObject("errorMessage", "You don't have permission to access this resource");
        modelAndView.addObject("troubleshooting", "Please ensure you have the required role/permissions or contact your administrator");
        modelAndView.addObject("backUrl", "/login");
        modelAndView.addObject("backText", "Back to Login");
        return modelAndView;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericExceptionWeb(Exception ex, WebRequest request) {
        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.addObject("errorCode", "500");
        modelAndView.addObject("errorTitle", "Internal Server Error");
        modelAndView.addObject("errorMessage", "An unexpected error occurred");
        modelAndView.addObject("troubleshooting", "Please try again later or contact support if the problem continues");
        modelAndView.addObject("backUrl", "/login");
        modelAndView.addObject("backText", "Back to Login");
        return modelAndView;
    }
}
