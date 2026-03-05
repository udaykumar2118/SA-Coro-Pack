package com.sacoro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MaterialInwardRequest {

    @NotBlank
    private String materialName;

    @NotNull
    private Integer gsm;

    @NotNull
    private Integer deckle;

    @NotNull
    private BigDecimal quantity;

    private String unit;
    private String remarks;
}