package com.sacoro.service;

import com.sacoro.dto.BottleneckResponse;
import com.sacoro.dto.MachineAnalyticsResponse;

import java.util.List;

public interface AnalyticsService {

    List<BottleneckResponse> getBottleneckAnalytics();

    List<MachineAnalyticsResponse> getMachineAnalytics();

}