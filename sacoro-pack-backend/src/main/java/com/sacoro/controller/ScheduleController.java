package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.GanttResponse;
import com.sacoro.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/gantt")
    public ApiResponse<List<GanttResponse>> getSchedule() {

        return ApiResponse.<List<GanttResponse>>builder()
                .success(true)
                .message("Production schedule fetched")
                .data(scheduleService.getGanttSchedule())
                .build();
    }
}