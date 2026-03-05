package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ProductionTimelineResponse {

    private String jobCardNo;
    private String station;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long durationMinutes;
}