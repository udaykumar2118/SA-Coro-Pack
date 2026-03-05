package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.LiveDashboardResponse;
import com.sacoro.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @GetMapping("/live")
    public ApiResponse<LiveDashboardResponse> liveDashboard() {

        return ApiResponse.<LiveDashboardResponse>builder()
                .success(true)
                .message("Live dashboard fetched")
                .data(dashboardService.getLiveDashboard())
                .build();
    }
}