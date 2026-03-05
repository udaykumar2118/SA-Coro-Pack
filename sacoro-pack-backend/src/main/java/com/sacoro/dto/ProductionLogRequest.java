package com.sacoro.dto;

import com.sacoro.entity.Station;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductionLogRequest {

    private Station station;
    private String machineName;
    private String shiftName;
    private Integer inputQty;
    private Integer outputQty;
    private Integer damagedQty;
    private BigDecimal productionQty;
    private LocalDateTime productionDate;
    private String remarks;
}