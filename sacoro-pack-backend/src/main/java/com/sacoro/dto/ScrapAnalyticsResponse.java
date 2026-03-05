package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScrapAnalyticsResponse {

    private String station;
    private long totalOutput;
    private long totalDamaged;
    private double scrapPercentage;
}