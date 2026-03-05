package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TraceabilityResponse {

    private String poNumber;
    private String customerName;

    private String jobCardNo;
    private String jobStatus;

    private Integer producedQty;
    private Integer dispatchedQty;

    private String vehicleNo;
    private String invoiceNo;

    private LocalDateTime dispatchDate;
}