package com.sacoro.controller;

import com.sacoro.dto.*;
import com.sacoro.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    // =====================================================
    // ✅ GRN
    // =====================================================
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY')")
    @PostMapping("/inward")
    public ApiResponse<InventoryResponse> materialInward(
            @RequestBody MaterialInwardRequest request) {

        InventoryResponse response = inventoryService.materialInward(request);

        return ApiResponse.<InventoryResponse>builder()
                .success(true)
                .message("Material inward recorded successfully")
                .data(response)
                .build();
    }
    // =====================================================
    // ✅ DASHBOARD
    // =====================================================
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY','SUPERVISOR')")
    @GetMapping("/dashboard")
    public ApiResponse<List<InventoryResponse>> dashboard() {

        return ApiResponse.<List<InventoryResponse>>builder()
                .success(true)
                .message("Inventory dashboard fetched")
                .data(inventoryService.getInventoryDashboard())
                .build();
    }

    // =====================================================
    // ✅ LOW STOCK
    // =====================================================
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY')")
    @GetMapping("/low-stock")
    public ApiResponse<List<InventoryResponse>> lowStock() {

        return ApiResponse.<List<InventoryResponse>>builder()
                .success(true)
                .message("Low stock materials fetched")
                .data(inventoryService.getLowStockMaterials())
                .build();
    }

    // =====================================================
    // ✅ SUMMARY
    // =====================================================
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY','SUPERVISOR')")
    @GetMapping("/summary")
    public ApiResponse<InventorySummaryResponse> summary() {

        return ApiResponse.<InventorySummaryResponse>builder()
                .success(true)
                .message("Inventory summary fetched")
                .data(inventoryService.getInventorySummary())
                .build();
    }
}