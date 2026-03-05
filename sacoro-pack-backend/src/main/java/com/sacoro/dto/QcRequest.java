package com.sacoro.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QcRequest {

    @NotNull
    private Integer checkedQty;

    @NotNull
    private Integer passedQty;

    @NotNull
    private Integer rejectedQty;

    private String remarks;
}