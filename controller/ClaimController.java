package com.university.lost.found.controller;

import com.university.lost.found.dto.ClaimRequestDTO;
import com.university.lost.found.dto.ClaimResponseDTO;
import com.university.lost.found.service.ClaimService;
import com.university.lost.found.service.UserUtilityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClaimController {

    @Autowired
    private ClaimService claimService;
    
    @Autowired
    private UserUtilityService userUtility;

    @PostMapping("/items/{itemId}/claims")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ClaimResponseDTO> createClaim(@PathVariable Long itemId, @RequestBody ClaimRequestDTO dto) {
        Long claimantId = userUtility.getCurrentUserId();
        ClaimResponseDTO claim = claimService.createClaim(itemId, dto, claimantId);
        return new ResponseEntity<>(claim, HttpStatus.CREATED);
    }

    @GetMapping("/claims/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ClaimResponseDTO>> getMyClaims() {
        Long claimantId = userUtility.getCurrentUserId();
        return ResponseEntity.ok(claimService.getClaimsByClaimant(claimantId));
    }
}