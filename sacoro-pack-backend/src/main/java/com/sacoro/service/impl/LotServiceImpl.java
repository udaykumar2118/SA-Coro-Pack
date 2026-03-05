package com.sacoro.service.impl;

import com.sacoro.entity.*;
import com.sacoro.repository.*;
import com.sacoro.service.LotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LotServiceImpl implements LotService {

    private final InventoryLotRepository lotRepository;
    private final InventoryRepository inventoryRepository;
    private final LotConsumptionRepository consumptionRepository;
    private final JobCardRepository jobCardRepository;
    private final ProductionLogRepository productionLogRepository;

    // =====================================================
    // ✅ CREATE LOT (GRN SCAN)
    // =====================================================
    @Override
    @Transactional
    public void createLot(Long inventoryId, String lotNumber, BigDecimal qty) {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        InventoryLot lot = lotRepository
                .findByInventory_IdAndLotNumber(inventoryId, lotNumber)
                .orElse(
                        InventoryLot.builder()
                                .inventory(inventory)
                                .lotNumber(lotNumber)
                                .receivedQty(BigDecimal.ZERO)
                                .availableQty(BigDecimal.ZERO)
                                .consumedQty(BigDecimal.ZERO)
                                .build()
                );

        lot.setReceivedQty(lot.getReceivedQty().add(qty));
        lot.setAvailableQty(lot.getAvailableQty().add(qty));

        lotRepository.save(lot);
    }

    // =====================================================
    // ✅ LOT CONSUMPTION (TRACEABILITY CORE)
    // =====================================================
    @Override
    @Transactional
    public void consumeFromLot(Long inventoryId,
                               String lotNumber,
                               BigDecimal qty,
                               Long jobCardId,
                               Long productionLogId) {

        InventoryLot lot = lotRepository
                .findByInventory_IdAndLotNumber(inventoryId, lotNumber)
                .orElseThrow(() -> new RuntimeException("Lot not found"));

        if (lot.getAvailableQty().compareTo(qty) < 0) {
            throw new RuntimeException("Lot insufficient qty");
        }

        lot.setAvailableQty(lot.getAvailableQty().subtract(qty));
        lot.setConsumedQty(lot.getConsumedQty().add(qty));
        lotRepository.save(lot);

        LotConsumption consumption = LotConsumption.builder()
                .lot(lot)
                .jobCard(jobCardId != null
                        ? jobCardRepository.findById(jobCardId).orElse(null)
                        : null)
                .productionLog(productionLogId != null
                        ? productionLogRepository.findById(productionLogId).orElse(null)
                        : null)
                .consumedQty(qty)
                .build();

        consumptionRepository.save(consumption);
    }
}