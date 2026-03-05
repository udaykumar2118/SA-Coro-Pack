package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class InventoryResponse {

    private Long id;
    private String materialName;
    private Integer gsm;
    private Integer deckle;
    private BigDecimal currentStock;
    private BigDecimal reservedStock;
    private BigDecimal availableStock;
    private BigDecimal minStockLevel;
    private String unit;
    private boolean lowStock;
}