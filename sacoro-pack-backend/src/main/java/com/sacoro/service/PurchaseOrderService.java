package com.sacoro.service;

import com.sacoro.dto.CreatePurchaseOrderRequest;
import com.sacoro.dto.PoApprovalRequest;
import com.sacoro.dto.PurchaseOrderResponse;

import java.util.List;

public interface PurchaseOrderService {

    PurchaseOrderResponse createPO(CreatePurchaseOrderRequest request);

    void approvePo(Long poId, PoApprovalRequest request);
    
    List<PurchaseOrderResponse> getAllPO();

    PurchaseOrderResponse getPOById(Long id);
}