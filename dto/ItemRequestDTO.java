package com.university.lost.found.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ItemRequestDTO {
    private String title;
    private String description;
    private String imageUrl;
    private String location;
    private LocalDate lostDate;
    private String type; // "LOST" or "FOUND"
}