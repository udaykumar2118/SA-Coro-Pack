package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.entity.JobCard;
import com.sacoro.service.JobCardService;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-cards")
@RequiredArgsConstructor
public class JobCardController {

    private final JobCardService jobCardService;

    // ✅ Start production
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR')")
    @PostMapping("/{id}/start")
    public ApiResponse<Void> startProduction(@PathVariable Long id) {

        jobCardService.startProduction(id);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Production started successfully")
                .data(null)
                .build();
    }

 // ✅ GET ALL JOB CARDS
    @PreAuthorize("hasAnyRole('ADMIN','SUPERVISOR','OPERATOR','QC','DISPATCH')")
    @GetMapping
    public ApiResponse<List<JobCard>> getAllJobCards() {

        List<JobCard> list = jobCardService.getAllJobCards();

        return ApiResponse.<List<JobCard>>builder()
                .success(true)
                .message("Job cards fetched successfully")
                .data(list)
                .build();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/assign-supervisor/{supervisorId}")
    public ApiResponse<Void> assignSupervisor(
            @PathVariable Long id,
            @PathVariable Long supervisorId) {

        jobCardService.assignSupervisor(id, supervisorId);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Supervisor assigned successfully")
                .build();
    }
}