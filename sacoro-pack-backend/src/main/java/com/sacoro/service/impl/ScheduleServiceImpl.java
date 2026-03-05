package com.sacoro.service.impl;

import com.sacoro.dto.GanttResponse;
import com.sacoro.entity.ProductionSchedule;
import com.sacoro.repository.ProductionScheduleRepository;
import com.sacoro.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ProductionScheduleRepository scheduleRepository;

    @Override
    public List<GanttResponse> getGanttSchedule() {

        List<ProductionSchedule> schedules = scheduleRepository.findAll();

        return schedules.stream()
                .map(s -> GanttResponse.builder()
                        .jobCardId(s.getJobCard().getId())
                        .jobCardNo(s.getJobCard().getJobCardNo())
                        .station(s.getStation().name())
                        .machine(s.getMachineName())
                        .plannedStart(s.getPlannedStart())
                        .plannedEnd(s.getPlannedEnd())
                        .actualStart(s.getActualStart())
                        .actualEnd(s.getActualEnd())
                        .status(s.getStatus().name())
                        .build())
                .toList();
    }
}