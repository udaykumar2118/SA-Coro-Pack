package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.dto.CreatePurchaseOrderRequest;
import com.sacoro.dto.PoApprovalRequest;
import com.sacoro.dto.PurchaseOrderResponse;
import com.sacoro.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/po")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService poService;

    // CREATE PO
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT')")
    @PostMapping
    public PurchaseOrderResponse createPO(
            @RequestBody CreatePurchaseOrderRequest request) {
        return poService.createPO(request);
    }

    // ADMIN APPROVE PO
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/approve")
    public ApiResponse<Void> approvePo(
            @PathVariable Long id,
            @RequestBody PoApprovalRequest request) {

        poService.approvePo(id, request);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("PO approved successfully")
                .build();
    }

    // GET ALL PO
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','SUPERVISOR','INVENTORY')")
    @GetMapping
    public List<PurchaseOrderResponse> getAllPO() {
        return poService.getAllPO();
    }

    // GET BY ID
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','SUPERVISOR','INVENTORY')")
    @GetMapping("/{id}")
    public PurchaseOrderResponse getById(@PathVariable Long id) {
        return poService.getPOById(id);
    }
}