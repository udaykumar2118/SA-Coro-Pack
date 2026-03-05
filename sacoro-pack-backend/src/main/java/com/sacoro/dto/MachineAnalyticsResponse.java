package com.sacoro.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineAnalyticsResponse {

    private String machineName;

    private Long totalLogs;

    private Long totalOutput;

    private Long totalScrap;

    private Double scrapPercentage;

    private Double utilizationPercentage;

}