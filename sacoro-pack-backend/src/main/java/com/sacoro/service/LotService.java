package com.sacoro.service;

import java.math.BigDecimal;

public interface LotService {

    void createLot(Long inventoryId, String lotNumber, BigDecimal qty);

    void consumeFromLot(Long inventoryId,
                        String lotNumber,
                        BigDecimal qty,
                        Long jobCardId,
                        Long productionLogId);
}