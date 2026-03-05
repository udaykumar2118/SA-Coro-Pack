package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.QcRequest;
import com.sacoro.service.QcService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qc")
@RequiredArgsConstructor
public class QcController {

    private final QcService qcService;

    @PreAuthorize("hasAnyRole('ADMIN','QC')")
    @PostMapping("/{jobCardId}/inspect")
    public ApiResponse<Void> inspect(
            @PathVariable Long jobCardId,
            @RequestBody QcRequest request) {

        qcService.inspect(jobCardId, request);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("QC completed successfully")
                .data(null)
                .build();
    }
}