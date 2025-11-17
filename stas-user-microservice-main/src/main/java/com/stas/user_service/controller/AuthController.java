package com.stas.user_service.controller;


import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.stas.user_service.DTO.UserDTO;
import com.stas.user_service.entity.User;
import com.stas.user_service.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signup(@RequestBody UserDTO userDTO) {
        return ResponseEntity.status(201).body(authService.signup(userDTO));
    }

    @PostMapping("/login")
    public ResponseEntity<UserDTO> login(@RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(authService.login(userDTO));
    }

    @PutMapping("/update")
    public ResponseEntity<UserDTO> update(@RequestBody UserDTO userDTO) {
        return ResponseEntity.ok(authService.update(userDTO));
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody UserDTO userDTO) {
        authService.changePassword(userDTO);
        return ResponseEntity.ok("Password updated successfully");
    }
    
    // ----------------------------------------------------
    // 1. Get user by ID
    // ----------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(authService.getUserById(id));
    }

    // ----------------------------------------------------
    // 2. Get user by Email
    // ----------------------------------------------------
    @GetMapping("/by-email")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(authService.getUserByEmail(email));
    }

    // ----------------------------------------------------
    // 3. Get users by role
    // ----------------------------------------------------
    @GetMapping("/by-role")
    public ResponseEntity<List<User>> getUsersByRole(@RequestParam String role) {
        return ResponseEntity.ok(authService.getUsersByRole(role));
    }

    // ----------------------------------------------------
    // 4. Get CURRENT user from Gateway header
    // ----------------------------------------------------
    @GetMapping
    public ResponseEntity<User> getCurrentUser(HttpServletRequest request) {
        return ResponseEntity.ok(authService.getCurrentUser(request));
    }
}
