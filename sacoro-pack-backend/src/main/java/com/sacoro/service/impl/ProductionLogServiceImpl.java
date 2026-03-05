package com.sacoro.service.impl;

import com.sacoro.dto.BottleneckResponse;
import com.sacoro.dto.ProductionLogRequest;
import com.sacoro.dto.ProductionTimelineResponse;
import com.sacoro.dto.ScanResponse;
import com.sacoro.dto.ScrapAnalyticsResponse;
import com.sacoro.entity.*;
import com.sacoro.repository.InventoryRepository;
import com.sacoro.repository.JobCardRepository;
import com.sacoro.repository.ProductionLogRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.NotificationService;
import com.sacoro.service.ProductionLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionLogServiceImpl implements ProductionLogService {

    private final ProductionLogRepository productionLogRepository;
    private final JobCardRepository jobCardRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService; // ⭐ REQUIRED
    private final InventoryRepository inventoryRepository;
    // =========================================================
    // ✅ LOG PRODUCTION
    // =========================================================
    @Override
    @Transactional
    public void logProduction(Long jobCardId, ProductionLogRequest request) {

        if (request.getStation() == null) {
            throw new RuntimeException("Station is required");
        }

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User operator = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int output = request.getOutputQty() != null ? request.getOutputQty() : 0;
        int damaged = request.getDamagedQty() != null ? request.getDamagedQty() : 0;

        BigDecimal productionQty =
                request.getProductionQty() != null
                        ? request.getProductionQty()
                        : BigDecimal.valueOf(Math.max(output - damaged, 0));

        User supervisor = jobCard.getAssignedSupervisor();

        String remarks =
                request.getRemarks() != null
                        ? request.getRemarks()
                        : "Production logged";

        ProductionLog log = ProductionLog.builder()
                .jobCard(jobCard)
                .station(request.getStation())
                .machineName(request.getMachineName())
                .shiftName(request.getShiftName())
                .inputQty(request.getInputQty())
                .outputQty(output)
                .damagedQty(damaged)
                .productionQty(productionQty)
                .productionDate(
                        request.getProductionDate() != null
                                ? request.getProductionDate()
                                : LocalDateTime.now()
                )
                .operator(operator)
                .supervisor(supervisor)
                .createdBy(operator)
                .remarks(remarks)
                .createdAt(LocalDateTime.now())
                .build();

        productionLogRepository.save(log);

        // ✅ move workflow
        moveJobToNextStation(jobCard, request.getStation());

        // 🔥 VERY IMPORTANT — delay detection
        checkDelay(jobCard);
    }

    // =========================================================
    // 🔥 WORKFLOW AUTOMATION
    // =========================================================
    private void moveJobToNextStation(JobCard jobCard, Station station) {

        switch (station) {
            case STATION1 -> jobCard.setStatus(JobStatus.STATION2);
            case STATION2 -> jobCard.setStatus(JobStatus.STATION3);
            case STATION3 -> jobCard.setStatus(JobStatus.QC);
            default -> throw new RuntimeException("Invalid station flow");
        }

        jobCardRepository.save(jobCard);
    }

    // =========================================================
    // 🚨 DELAY ALERT ENGINE (CLIENT REQUIREMENT)
    // =========================================================
    private void checkDelay(JobCard jobCard) {

        if (jobCard.getUpdatedAt() == null) return;

        long minutes = Duration.between(
                jobCard.getUpdatedAt(),
                LocalDateTime.now()
        ).toMinutes();

        // threshold configurable later
        if (minutes > 120) {
            notificationService.notifyLowStock(
                    "Job " + jobCard.getJobCardNo() + " delayed > 120 minutes"
            );
        }
    }

    // =========================================================
    // 📊 BOTTLENECK ANALYTICS
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public List<BottleneckResponse> getBottleneckAnalysis() {

        List<ProductionLog> logs = productionLogRepository.findAll();

        if (logs.isEmpty()) {
            return List.of();
        }

        Map<Station, List<ProductionLog>> grouped =
                logs.stream()
                        .collect(Collectors.groupingBy(ProductionLog::getStation));

        List<BottleneckResponse> responses = grouped.entrySet().stream()
                .map(entry -> {

                    long totalOutput = entry.getValue().stream()
                            .mapToLong(l -> l.getOutputQty() != null ? l.getOutputQty() : 0)
                            .sum();

                    long totalLogs = entry.getValue().size();

                    double avgOutput = totalLogs == 0
                            ? 0
                            : (double) totalOutput / totalLogs;

                    return BottleneckResponse.builder()
                            .station(entry.getKey())
                            .totalLogs(totalLogs)
                            .totalOutput(totalOutput)
                            .avgOutputPerLog(avgOutput)
                            .bottleneck(false)
                            .build();
                })
                .toList();

        responses.stream()
                .min((a, b) ->
                        Double.compare(a.getAvgOutputPerLog(), b.getAvgOutputPerLog()))
                .ifPresent(b -> b.setBottleneck(true));

        return responses;
    }

    // =========================================================
    // 📊 GANTT TIMELINE
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public List<ProductionTimelineResponse> getTimeline(Long jobCardId) {

        List<ProductionLog> logs =
                productionLogRepository.findByJobCardId(jobCardId);

        return logs.stream()
                .map(log -> ProductionTimelineResponse.builder()
                        .jobCardNo(log.getJobCard().getJobCardNo())
                        .station(log.getStation().name())
                        .startTime(log.getCreatedAt())
                        .endTime(log.getProductionDate())
                        .durationMinutes(
                                log.getProductionDate() != null
                                        ? Duration.between(
                                                log.getCreatedAt(),
                                                log.getProductionDate())
                                                .toMinutes()
                                        : 0
                        )
                        .build())
                .toList();
    }

    // =========================================================
    // 📊 SCRAP ANALYTICS
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public List<ScrapAnalyticsResponse> getScrapAnalytics() {

        return productionLogRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(ProductionLog::getStation))
                .entrySet()
                .stream()
                .map(e -> {

                    long output = e.getValue().stream()
                            .mapToLong(l -> l.getOutputQty() != null ? l.getOutputQty() : 0)
                            .sum();

                    long damaged = e.getValue().stream()
                            .mapToLong(l -> l.getDamagedQty() != null ? l.getDamagedQty() : 0)
                            .sum();

                    double percent = output == 0 ? 0 : (damaged * 100.0 / output);

                    return ScrapAnalyticsResponse.builder()
                            .station(e.getKey().name())
                            .totalOutput(output)
                            .totalDamaged(damaged)
                            .scrapPercentage(percent)
                            .build();
                })
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public ScanResponse scanBarcode(String barcode) {

        if (barcode == null || barcode.isBlank()) {
            throw new RuntimeException("Barcode is required");
        }

        // 🔍 check inventory
        var invOpt = inventoryRepository.findByBarcode(barcode);

        if (invOpt.isPresent()) {
            Inventory inv = invOpt.get();

            return ScanResponse.builder()
                    .type("MATERIAL")
                    .id(inv.getId())
                    .name(inv.getMaterialName())
                    .status("AVAILABLE")
                    .build();
        }

        // 🔍 check job card
        var jobOpt = jobCardRepository.findByBarcode(barcode);

        if (jobOpt.isPresent()) {
            JobCard job = jobOpt.get();

            return ScanResponse.builder()
                    .type("JOB_CARD")
                    .id(job.getId())
                    .name(job.getJobCardNo())
                    .status(job.getStatus().name())
                    .build();
        }

        throw new RuntimeException("Barcode not found: " + barcode);    }
}