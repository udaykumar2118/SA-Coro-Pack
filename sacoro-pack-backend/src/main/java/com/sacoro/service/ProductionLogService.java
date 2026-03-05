package com.sacoro.service;

import com.sacoro.dto.*;
import java.util.List;

public interface ProductionLogService {

    void logProduction(Long jobCardId, ProductionLogRequest request);

    List<BottleneckResponse> getBottleneckAnalysis();

    List<ProductionTimelineResponse> getTimeline(Long jobCardId);

    List<ScrapAnalyticsResponse> getScrapAnalytics();

    // ⭐⭐⭐ ADD THIS
    ScanResponse scanBarcode(String barcode);
}