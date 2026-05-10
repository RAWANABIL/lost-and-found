package com.university.lost.found.controller;

import com.university.lost.found.dto.AdminClaimUpdateDTO;
import com.university.lost.found.dto.ClaimResponseDTO;
import com.university.lost.found.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/claims")
@PreAuthorize("hasRole('ADMIN')")
public class AdminClaimController {

    @Autowired
    private ClaimService claimService;

    @GetMapping
    public ResponseEntity<List<ClaimResponseDTO>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ClaimResponseDTO>> getPendingClaims() {
        return ResponseEntity.ok(claimService.getPendingClaims());
    }

    @PutMapping("/{claimId}")
    public ResponseEntity<ClaimResponseDTO> updateClaimStatus(@PathVariable Long claimId, @RequestBody AdminClaimUpdateDTO updateDTO) {
        return ResponseEntity.ok(claimService.updateClaimStatus(claimId, updateDTO));
    }
}