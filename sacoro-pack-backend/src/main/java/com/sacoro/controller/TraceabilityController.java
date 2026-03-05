package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.LotTraceabilityResponse;
import com.sacoro.service.TraceabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traceability")
@RequiredArgsConstructor
public class TraceabilityController {

    private final TraceabilityService traceabilityService;

    @PreAuthorize("hasAnyRole('ADMIN','QC','SUPERVISOR')")
    @GetMapping("/lot/{lotNumber}")
    public ApiResponse<List<LotTraceabilityResponse>> traceLot(
            @PathVariable String lotNumber) {

        return ApiResponse.<List<LotTraceabilityResponse>>builder()
                .success(true)
                .message("Lot traceability fetched")
                .data(traceabilityService.traceLot(lotNumber))
                .build();
    }
}