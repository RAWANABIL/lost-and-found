package com.university.lost.found.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String imageUrl;
    private String location;
    private LocalDate lostDate;
    private String type;      // LOST/FOUND
    private String status;    // PENDING/CLAIMED/RESOLVED
    private String posterName;
    private String posterEmail;
    private LocalDateTime createdAt;
}