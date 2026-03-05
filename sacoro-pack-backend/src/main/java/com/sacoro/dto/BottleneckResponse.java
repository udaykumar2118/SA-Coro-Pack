package com.sacoro.dto;

import com.sacoro.entity.Station;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BottleneckResponse {

    private Station station;
    private long totalLogs;
    private long totalOutput;
    private double avgOutputPerLog;
    private boolean bottleneck;
}