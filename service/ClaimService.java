package com.university.lost.found.service;

import com.university.lost.found.dto.ClaimRequestDTO;
import com.university.lost.found.dto.ClaimResponseDTO;
import com.university.lost.found.dto.AdminClaimUpdateDTO;
import com.university.lost.found.entity.Claim;
import com.university.lost.found.entity.Item;
import com.university.lost.found.entity.User;
import com.university.lost.found.repository.ClaimRepository;
import com.university.lost.found.repository.ItemRepository;
import com.university.lost.found.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClaimService {

    @Autowired
    private ClaimRepository claimRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private UserRepository userRepository;

    public ClaimResponseDTO createClaim(Long itemId, ClaimRequestDTO dto, Long claimantId) {
        Item item = itemRepository.findById(itemId).orElseThrow(() -> new RuntimeException("Item not found"));
        User claimant = userRepository.findById(claimantId).orElseThrow(() -> new RuntimeException("User not found"));
        
        // Cannot claim your own item
        if (item.getUser().getId().equals(claimantId)) {
            throw new IllegalArgumentException("You cannot claim your own lost/found item");
        }
        
        // Optional: Prevent duplicate pending claim
        boolean alreadyClaimed = claimRepository.findByItemId(itemId).stream().anyMatch(c -> c.getClaimant().getId().equals(claimantId) && c.getStatus() == Claim.ClaimStatus.PENDING);
        if (alreadyClaimed) {
            throw new IllegalArgumentException("You already have a pending claim for this item");
        }
        
        Claim claim = Claim.builder()
                .description(dto.getDescription())
                .status(Claim.ClaimStatus.PENDING)
                .item(item)
                .claimant(claimant)
                .build();
        
        Claim saved = claimRepository.save(claim);
        return convertToDto(saved);
    }

    public List<ClaimResponseDTO> getClaimsByClaimant(Long claimantId) {
        List<Claim> claims = claimRepository.findByClaimantId(claimantId);
        return claims.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<ClaimResponseDTO> getAllClaims() {
        List<Claim> claims = claimRepository.findAll();
        return claims.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<ClaimResponseDTO> getPendingClaims() {
        List<Claim> claims = claimRepository.findByStatus(Claim.ClaimStatus.PENDING);
        return claims.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @Transactional
    public ClaimResponseDTO updateClaimStatus(Long claimId, AdminClaimUpdateDTO updateDTO) {
        Claim claim = claimRepository.findById(claimId).orElseThrow(() -> new RuntimeException("Claim not found"));
        
        Claim.ClaimStatus newStatus = Claim.ClaimStatus.valueOf(updateDTO.getStatus());
        claim.setStatus(newStatus);
        if (updateDTO.getAdminNotes() != null) {
            claim.setAdminNotes(updateDTO.getAdminNotes());
        }
        
        // If approved, update the associated item's status to CLAIMED
        if (newStatus == Claim.ClaimStatus.APPROVED) {
            Item item = claim.getItem();
            item.setStatus(Item.ItemStatus.CLAIMED);
            itemRepository.save(item);
        }
        
        Claim updated = claimRepository.save(claim);
        return convertToDto(updated);
    }

    private ClaimResponseDTO convertToDto(Claim claim) {
        return ClaimResponseDTO.builder()
                .id(claim.getId())
                .description(claim.getDescription())
                .status(claim.getStatus().name())
                .adminNotes(claim.getAdminNotes())
                .claimantName(claim.getClaimant().getName())
                .claimantEmail(claim.getClaimant().getEmail())
                .itemId(claim.getItem().getId())
                .itemTitle(claim.getItem().getTitle())
                .createdAt(claim.getCreatedAt())
                .build();
    }
}