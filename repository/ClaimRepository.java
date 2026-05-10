package com.university.lost.found.repository;

import com.university.lost.found.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByClaimantId(Long claimantId);
    List<Claim> findByItemId(Long itemId);
    List<Claim> findByStatus(Claim.ClaimStatus status);
}