package com.sacoro.service;

import com.sacoro.dto.InventoryResponse;
import com.sacoro.dto.InventorySummaryResponse;
import com.sacoro.dto.MaterialInwardRequest;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryService {

    void reserveMaterial(
            String materialName,
            Integer gsm,
            Integer deckle,
            BigDecimal qty,
            String referenceType,
            Long referenceId
    );

    void consumeReservedMaterial(
            String materialName,
            Integer gsm,
            Integer deckle,
            BigDecimal quantity,
            String referenceType,
            Long referenceId
    );

    // ✅ FIXED — now returns response
    InventoryResponse materialInward(MaterialInwardRequest request);

    // 🔥 STEP-4 APIs
    List<InventoryResponse> getInventoryDashboard();

    List<InventoryResponse> getLowStockMaterials();

    InventorySummaryResponse getInventorySummary();
}