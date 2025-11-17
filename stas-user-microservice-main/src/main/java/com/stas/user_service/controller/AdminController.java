package com.stas.user_service.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stas.user_service.DTO.CreateOrUpdateUserRequest;
import com.stas.user_service.DTO.SkillRequest;
import com.stas.user_service.service.AdminService;

// Admin endpoints - directly use service implementation
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard-data")
    public ResponseEntity<?> getAdminDashboardData() {
        return adminService.getAdminDashboardData();
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsersForManagement(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "limit", defaultValue = "20") int limit,
            @RequestParam(value = "role", required = false) String role) {
        return adminService.getAllUsersForManagement(page, limit, role);
    }

    @PostMapping("/create-admin")
    public ResponseEntity<?> createAdmin(@RequestBody CreateOrUpdateUserRequest req) {
        return adminService.createAdmin(req);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") Long id, @RequestBody CreateOrUpdateUserRequest req) {
        return adminService.updateUser(id, req);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") Long id) {
        return adminService.deleteUser(id);
    }

    @GetMapping("/skills")
    public ResponseEntity<?> getAllSkills() {
        return adminService.getAllSkills();
    }

    @PostMapping("/skills")
    public ResponseEntity<?> addSkill(@RequestBody SkillRequest req) {
        return adminService.addSkill(req);
    }

    @DeleteMapping("/skills/{id}")
    public ResponseEntity<?> deleteSkill(@PathVariable("id") Long id) {
        return adminService.deleteSkill(id);
    }
}

