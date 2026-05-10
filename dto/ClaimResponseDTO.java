package com.university.lost.found.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimResponseDTO {
    private Long id;
    private String description;
    private String status; // PENDING/APPROVED/REJECTED
    private String adminNotes;
    private String claimantName;
    private String claimantEmail;
    private Long itemId;
    private String itemTitle;
    private LocalDateTime createdAt;
}