package com.sacoro.service.impl;

import com.sacoro.dto.MachineAnalyticsResponse;
import com.sacoro.repository.ProductionLogRepository;
import com.sacoro.service.MachineAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MachineAnalyticsServiceImpl implements MachineAnalyticsService {

    private final ProductionLogRepository productionLogRepository;

    @Override
    public List<MachineAnalyticsResponse> getMachineAnalytics() {

        List<Object[]> rows = productionLogRepository.getMachineAnalytics();

        return rows.stream().map(r -> {

            String machine = (String) r[0];
            Long logs = (Long) r[1];
            Long output = r[2] == null ? 0 : ((Number) r[2]).longValue();
            Long scrap = r[3] == null ? 0 : ((Number) r[3]).longValue();

            double scrapPercent = output == 0 ? 0 : (scrap * 100.0 / output);

            double utilization = Math.min(100.0, logs * 10.0);

            return MachineAnalyticsResponse.builder()
                    .machineName(machine)
                    .totalLogs(logs)
                    .totalOutput(output)
                    .totalScrap(scrap)
                    .scrapPercentage(scrapPercent)
                    .utilizationPercentage(utilization)
                    .build();

        }).toList();
    }
}