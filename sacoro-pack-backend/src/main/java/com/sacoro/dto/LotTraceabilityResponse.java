package com.sacoro.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LotTraceabilityResponse {

    private String lotNumber;

    private String materialName;

    private Long jobCardId;

    private String jobCardNo;

    private String station;

    private Integer outputQty;

    private Integer damagedQty;

    private String qcStatus;

    private Integer dispatchedQty;

}