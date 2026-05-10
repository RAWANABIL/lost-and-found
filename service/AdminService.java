package com.university.lost.found.service;

import com.university.lost.found.dto.*;
import com.university.lost.found.entity.Claim;
import com.university.lost.found.entity.Item;
import com.university.lost.found.entity.User;
import com.university.lost.found.repository.ClaimRepository;
import com.university.lost.found.repository.ItemRepository;
import com.university.lost.found.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private ClaimRepository claimRepository;

    // ---------- User Management ----------
    public Page<UserResponseDTO> getAllUsers(String search, Pageable pageable) {
        Page<User> users = userRepository.searchUsers(search, pageable);
        return users.map(this::convertToUserDto);
    }

    public UserResponseDTO getUserDetails(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToUserDto(user);
    }

    @Transactional
    public UserResponseDTO updateUserRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(User.Role.valueOf(newRole));
        User saved = userRepository.save(user);
        return convertToUserDto(saved);
    }

    @Transactional
    public UserResponseDTO toggleUserEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(enabled);
        User saved = userRepository.save(user);
        return convertToUserDto(saved);
    }

    // ---------- Item Management (Admin override) ----------
    public Page<ItemResponseDTO> getAllItemsForAdmin(String type, String status, String location,
                                                     Long userId, String keyword, Pageable pageable) {
        Item.ItemType itemType = type != null ? Item.ItemType.valueOf(type) : null;
        Item.ItemStatus itemStatus = status != null ? Item.ItemStatus.valueOf(status) : null;
        Page<Item> items = itemRepository.searchItemsAdmin(itemType, itemStatus, location, userId, keyword, pageable);
        return items.map(this::convertToItemDto);
    }

    @Transactional
    public ItemResponseDTO adminUpdateItem(Long itemId, ItemRequestDTO dto) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
        item.setLocation(dto.getLocation());
        item.setLostDate(dto.getLostDate());
        if (dto.getType() != null) {
            item.setType(Item.ItemType.valueOf(dto.getType()));
        }
        Item saved = itemRepository.save(item);
        return convertToItemDto(saved);
    }

    @Transactional
    public void adminDeleteItem(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        itemRepository.delete(item);
    }

    // ---------- Dashboard Statistics ----------
    public StatsDTO getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalItems = itemRepository.count();
        long totalClaims = claimRepository.count();
        long pendingClaims = claimRepository.findByStatus(Claim.ClaimStatus.PENDING).size();
        long lostItems = itemRepository.searchItemsAdmin(Item.ItemType.LOST, null, null, null, null, Pageable.unpaged()).getTotalElements();
        long foundItems = itemRepository.searchItemsAdmin(Item.ItemType.FOUND, null, null, null, null, Pageable.unpaged()).getTotalElements();

        return StatsDTO.builder()
                .totalUsers(totalUsers)
                .totalItems(totalItems)
                .totalClaims(totalClaims)
                .pendingClaims(pendingClaims)
                .lostItems(lostItems)
                .foundItems(foundItems)
                .build();
    }

    // ---------- Private Converters ----------
    private UserResponseDTO convertToUserDto(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private ItemResponseDTO convertToItemDto(Item item) {
        return ItemResponseDTO.builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imageUrl(item.getImageUrl())
                .location(item.getLocation())
                .lostDate(item.getLostDate())
                .type(item.getType().name())
                .status(item.getStatus().name())
                .posterName(item.getUser().getName())
                .posterEmail(item.getUser().getEmail())
                .createdAt(item.getCreatedAt())
                .build();
    }
}