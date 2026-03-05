package com.sacoro.dto;

import com.sacoro.entity.PoStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PurchaseOrderResponse {

    private Long id;
    private String poNumber;
    private String customerName;
    private String productName;
    private Integer quantity;
    private Integer gsm;
    private Integer deckle;
    private PoStatus status;
    private LocalDateTime createdAt;
}