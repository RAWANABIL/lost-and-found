package com.university.lost.found.dto;

import lombok.Data;

@Data
public class AdminClaimUpdateDTO {
    private String status; // "APPROVED" or "REJECTED"
    private String adminNotes;
}