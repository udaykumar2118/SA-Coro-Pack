package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class InventorySummaryResponse {

    private long totalMaterials;
    private long lowStockCount;
    private BigDecimal totalStock;
}