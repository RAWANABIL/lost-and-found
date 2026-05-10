package com.university.lost.found.service;

import com.university.lost.found.dto.ItemRequestDTO;
import com.university.lost.found.dto.ItemResponseDTO;
import com.university.lost.found.entity.Item;
import com.university.lost.found.entity.User;
import com.university.lost.found.repository.ItemRepository;
import com.university.lost.found.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private UserRepository userRepository;

    public ItemResponseDTO createItem(ItemRequestDTO dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Item item = Item.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .imageUrl(dto.getImageUrl())
                .location(dto.getLocation())
                .lostDate(dto.getLostDate())
                .type(Item.ItemType.valueOf(dto.getType()))
                .status(Item.ItemStatus.PENDING)
                .user(user)
                .build();
        
        Item saved = itemRepository.save(item);
        return convertToDto(saved);
    }

    public List<ItemResponseDTO> searchItems(String type, String status, String location, LocalDate startDate, LocalDate endDate, String keyword) {
        Item.ItemType itemType = type != null ? Item.ItemType.valueOf(type) : null;
        Item.ItemStatus itemStatus = status != null ? Item.ItemStatus.valueOf(status) : null;
        
        List<Item> items = itemRepository.searchItems(itemType, itemStatus, location, startDate, endDate, keyword);
        return items.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public ItemResponseDTO getItem(Long id) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
        return convertToDto(item);
    }

    @Transactional
    public ItemResponseDTO updateItem(Long id, ItemRequestDTO dto, Long currentUserId, boolean isAdmin) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
        
        // Check permission: only owner or admin
        if (!item.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new AccessDeniedException("You can only edit your own items");
        }
        
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
        item.setLocation(dto.getLocation());
        item.setLostDate(dto.getLostDate());
        // type and status can also be updated if needed
        if (dto.getType() != null) {
            item.setType(Item.ItemType.valueOf(dto.getType()));
        }
        
        Item updated = itemRepository.save(item);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteItem(Long id, Long currentUserId, boolean isAdmin) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
        if (!item.getUser().getId().equals(currentUserId) && !isAdmin) {
            throw new AccessDeniedException("You can only delete your own items");
        }
        itemRepository.delete(item);
    }

    private ItemResponseDTO convertToDto(Item item) {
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
    
    // Helper to get item (internal use)
    public Item getItemEntity(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
    }
}