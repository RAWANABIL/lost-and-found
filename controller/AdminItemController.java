package com.university.lost.found.controller;

import com.university.lost.found.dto.ItemRequestDTO;
import com.university.lost.found.dto.ItemResponseDTO;
import com.university.lost.found.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/items")
@PreAuthorize("hasRole('ADMIN')")
public class AdminItemController {

    @Autowired
    private AdminService adminService;

    @GetMapping
    public ResponseEntity<Page<ItemResponseDTO>> getAllItems(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllItemsForAdmin(type, status, location, userId, keyword, pageable));
    }

    @PutMapping("/{itemId}")
    public ResponseEntity<ItemResponseDTO> updateItem(@PathVariable Long itemId, @RequestBody ItemRequestDTO dto) {
        return ResponseEntity.ok(adminService.adminUpdateItem(itemId, dto));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId) {
        adminService.adminDeleteItem(itemId);
        return ResponseEntity.noContent().build();
    }
}