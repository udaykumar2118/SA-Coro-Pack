package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.BottleneckResponse;
import com.sacoro.dto.ProductionLogRequest;
import com.sacoro.dto.ProductionTimelineResponse;
import com.sacoro.dto.ScanResponse;
import com.sacoro.dto.ScrapAnalyticsResponse;
import com.sacoro.service.ProductionLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production")
@RequiredArgsConstructor
public class ProductionLogController {
private final ProductionLogService productionLogService;

// LOG PRODUCTION
@PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERATOR')")
@PostMapping("/{jobCardId}/log")
public ApiResponse<Void> logProduction(
        @PathVariable Long jobCardId,
        @RequestBody ProductionLogRequest request) {

    productionLogService.logProduction(jobCardId, request);

    return ApiResponse.<Void>builder()
            .success(true)
            .message("Production logged successfully")
            .build();
}

// BOTTLENECK ANALYTICS
@PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
@GetMapping("/bottleneck")
public ApiResponse<List<BottleneckResponse>> bottleneck() {

    return ApiResponse.<List<BottleneckResponse>>builder()
            .success(true)
            .message("Bottleneck analysis fetched")
            .data(productionLogService.getBottleneckAnalysis())
            .build();
}

// SCRAP ANALYTICS 
@PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
@GetMapping("/scrap")
public ApiResponse<List<ScrapAnalyticsResponse>> scrap() {

    return ApiResponse.<List<ScrapAnalyticsResponse>>builder()
            .success(true)
            .message("Scrap analytics fetched")
            .data(productionLogService.getScrapAnalytics())
            .build();
}

// GANTT TIMELINE
@PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
@GetMapping("/{jobCardId}/timeline")
public ApiResponse<List<ProductionTimelineResponse>> timeline(
        @PathVariable Long jobCardId) {

    return ApiResponse.<List<ProductionTimelineResponse>>builder()
            .success(true)
            .message("Production timeline fetched")
            .data(productionLogService.getTimeline(jobCardId))
            .build();
}
@PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERATOR','INVENTORY')")
@GetMapping("/scan/{barcode}")
public ApiResponse<ScanResponse> scan(@PathVariable String barcode) {

    return ApiResponse.<ScanResponse>builder()
            .success(true)
            .message("Scan successful")
            .data(productionLogService.scanBarcode(barcode))
            .build();
}
}

