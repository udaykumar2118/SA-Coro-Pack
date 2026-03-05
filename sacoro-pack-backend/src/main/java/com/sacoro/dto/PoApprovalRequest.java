package com.sacoro.dto;

import lombok.Data;

@Data
public class PoApprovalRequest {

    private boolean approved;
    private String remarks;
}