package com.university.lost.found.controller;

import com.university.lost.found.dto.RoleUpdateDTO;
import com.university.lost.found.dto.UserEnabledUpdateDTO;
import com.university.lost.found.dto.UserResponseDTO;
import com.university.lost.found.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private AdminService adminService;

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> getAllUsers(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllUsers(search, pageable));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.getUserDetails(userId));
    }

    @PutMapping("/{userId}/role")
    public ResponseEntity<UserResponseDTO> updateRole(@PathVariable Long userId, @RequestBody RoleUpdateDTO roleDto) {
        return ResponseEntity.ok(adminService.updateUserRole(userId, roleDto.getRole()));
    }

    @PutMapping("/{userId}/enabled")
    public ResponseEntity<UserResponseDTO> updateEnabled(@PathVariable Long userId, @RequestBody UserEnabledUpdateDTO enabledDto) {
        return ResponseEntity.ok(adminService.toggleUserEnabled(userId, enabledDto.isEnabled()));
    }

}
