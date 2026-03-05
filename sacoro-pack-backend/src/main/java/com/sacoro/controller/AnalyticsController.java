package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.BottleneckResponse;
import com.sacoro.dto.MachineAnalyticsResponse;
import com.sacoro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // Bottleneck analytics
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @GetMapping("/bottleneck")
    public ApiResponse<List<BottleneckResponse>> bottleneck() {

        return ApiResponse.<List<BottleneckResponse>>builder()
                .success(true)
                .message("Bottleneck analytics fetched")
                .data(analyticsService.getBottleneckAnalytics())
                .build();
    }

    // Machine Utilization analytics
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @GetMapping("/machines")
    public ApiResponse<List<MachineAnalyticsResponse>> machines() {

        return ApiResponse.<List<MachineAnalyticsResponse>>builder()
                .success(true)
                .message("Machine analytics fetched")
                .data(analyticsService.getMachineAnalytics())
                .build();
    }
}