package com.sacoro.dto;

import lombok.Data;

@Data
public class CreatePurchaseOrderRequest {

    private String poNumber;
    private String customerName;
    private String productName;
    private Integer quantity;
    private Integer gsm;
    private Integer deckle;
}