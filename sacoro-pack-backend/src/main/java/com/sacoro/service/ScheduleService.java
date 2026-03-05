package com.sacoro.service;

import com.sacoro.dto.GanttResponse;

import java.util.List;

public interface ScheduleService {

    List<GanttResponse> getGanttSchedule();

}