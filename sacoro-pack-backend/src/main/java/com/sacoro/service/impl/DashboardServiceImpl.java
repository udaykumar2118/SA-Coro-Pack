package com.sacoro.service.impl;

import com.sacoro.dto.LiveDashboardResponse;
import com.sacoro.entity.JobStatus;
import com.sacoro.repository.JobCardRepository;
import com.sacoro.repository.ProductionLogRepository;
import com.sacoro.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final JobCardRepository jobCardRepository;
    private final ProductionLogRepository productionLogRepository;

    @Override
    @Transactional(readOnly = true)
    public LiveDashboardResponse getLiveDashboard() {

        // Running jobs
        long runningJobs =
                jobCardRepository.countByStatusNot(JobStatus.COMPLETED);

        // Completed today
        long completedToday =
                jobCardRepository.countCompletedToday();

        // Today's production
        BigDecimal todayProduction =
                productionLogRepository.getTodayProduction();

        if (todayProduction == null) {
            todayProduction = BigDecimal.ZERO;
        }

        // WIP distribution
        Map<String, Long> wipMap = new HashMap<>();

        List<Object[]> rows = jobCardRepository.getWipByStation();

        for (Object[] r : rows) {

            String station = r[0].toString();
            Long count = ((Number) r[1]).longValue();

            wipMap.put(station, count);
        }

        return LiveDashboardResponse.builder()
                .runningJobs(runningJobs)
                .completedToday(completedToday)
                .totalProductionToday(todayProduction)
                .wipByStation(wipMap)
                .build();
    }
}