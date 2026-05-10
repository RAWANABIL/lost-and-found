package com.university.lost.found.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsDTO {
    private long totalUsers;
    private long totalItems;
    private long totalClaims;
    private long pendingClaims;
    private long lostItems;
    private long foundItems;
}