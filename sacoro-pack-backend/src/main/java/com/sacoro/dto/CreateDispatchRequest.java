package com.sacoro.dto;

import lombok.Data;

@Data
public class CreateDispatchRequest {

    private Integer dispatchedQty;
    private String vehicleNo;
    private String invoiceNo;
}