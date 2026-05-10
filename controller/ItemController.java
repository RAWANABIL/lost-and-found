package com.university.lost.found.controller;

import com.university.lost.found.dto.ItemRequestDTO;
import com.university.lost.found.dto.ItemResponseDTO;
import com.university.lost.found.service.ItemService;
import com.university.lost.found.service.UserUtilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    @Autowired
    private UserUtilityService userUtilityService;

    @Autowired
    private ItemService itemService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ItemResponseDTO> createItem(@RequestBody ItemRequestDTO dto, Authentication auth) {
        Long userId = userUtilityService.getCurrentUserId();
        ItemResponseDTO created = itemService.createItem(dto, userId);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<ItemResponseDTO>> searchItems(@RequestParam(required = false) String type, 
                                                            @RequestParam(required = false) String status, @RequestParam(required = false) String location,
                                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate, 
                                                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate, 
                                                            @RequestParam(required = false) String keyword) {

        List<ItemResponseDTO> items = itemService.searchItems(type, status, location, startDate, endDate, keyword);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ItemResponseDTO> getItem(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItem(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<ItemResponseDTO> updateItem(@PathVariable Long id, @RequestBody ItemRequestDTO dto, Authentication auth) {
        Long userId = userUtilityService.getCurrentUserId();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(granted -> granted.getAuthority().equals("ROLE_ADMIN"));
        ItemResponseDTO updated = itemService.updateItem(id, dto, userId, isAdmin);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id, Authentication auth) {
        Long userId = userUtilityService.getCurrentUserId();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(granted -> granted.getAuthority().equals("ROLE_ADMIN"));
        itemService.deleteItem(id, userId, isAdmin);
        return ResponseEntity.noContent().build();
    }
}