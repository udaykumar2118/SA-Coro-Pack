package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class LiveDashboardResponse {

    private long runningJobs;

    private long completedToday;

    private BigDecimal totalProductionToday;

    private Map<String, Long> wipByStation;

}