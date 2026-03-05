package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.CreateDispatchRequest;
import com.sacoro.dto.TraceabilityResponse;
import com.sacoro.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final DispatchService dispatchService;

    // DISPATCH
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCH')")
    @PostMapping("/{jobCardId}")
    public ApiResponse<Void> dispatch(
            @PathVariable Long jobCardId,
            @RequestBody CreateDispatchRequest request) {

        dispatchService.dispatch(jobCardId, request);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Order dispatched successfully")
                .build();
    }

    // TRACEABILITY
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCH','SUPERVISOR')")
    @GetMapping("/{jobCardId}/traceability")
    public ApiResponse<TraceabilityResponse> traceability(
            @PathVariable Long jobCardId) {

        return ApiResponse.<TraceabilityResponse>builder()
                .success(true)
                .message("Traceability fetched")
                .data(dispatchService.getTraceability(jobCardId))
                .build();
    }
}