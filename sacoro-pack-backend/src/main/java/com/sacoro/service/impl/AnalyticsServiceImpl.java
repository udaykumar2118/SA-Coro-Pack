package com.sacoro.service.impl;

import com.sacoro.dto.BottleneckResponse;
import com.sacoro.dto.MachineAnalyticsResponse;
import com.sacoro.entity.Station;
import com.sacoro.repository.ProductionLogRepository;
import com.sacoro.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ProductionLogRepository productionLogRepository;

    // =========================================================
    // BOTTLENECK ANALYTICS
    // =========================================================
    @Override
    public List<BottleneckResponse> getBottleneckAnalytics() {

        List<Object[]> rows = productionLogRepository.getBottleneckAnalytics();

        return rows.stream().map(r -> {

            Station station = (Station) r[0];
            Long logs = ((Number) r[1]).longValue();
            Long output = r[2] == null ? 0 : ((Number) r[2]).longValue();

            double avg = logs == 0 ? 0 : (double) output / logs;

            return BottleneckResponse.builder()
                    .station(station)
                    .totalLogs(logs)
                    .totalOutput(output)
                    .avgOutputPerLog(avg)
                    .bottleneck(false)
                    .build();

        }).toList();
    }

    // =========================================================
    // MACHINE UTILIZATION ANALYTICS
    // =========================================================
    @Override
    public List<MachineAnalyticsResponse> getMachineAnalytics() {

        List<Object[]> rows = productionLogRepository.getMachineAnalytics();

        return rows.stream().map(r -> {

            String machine = (String) r[0];
            Long logs = ((Number) r[1]).longValue();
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