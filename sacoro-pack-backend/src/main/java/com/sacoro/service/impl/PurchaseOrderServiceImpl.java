package com.sacoro.service.impl;

import com.sacoro.dto.CreatePurchaseOrderRequest;
import com.sacoro.dto.PoApprovalRequest;
import com.sacoro.dto.PurchaseOrderResponse;
import com.sacoro.entity.*;
import com.sacoro.repository.JobCardRepository;
import com.sacoro.repository.PurchaseOrderRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.InventoryService;
import com.sacoro.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    private final PurchaseOrderRepository poRepository;
    private final JobCardRepository jobCardRepository;
    private final InventoryService inventoryService;
    private final UserRepository userRepository;

    
    @Override
    @Transactional
    public PurchaseOrderResponse createPO(CreatePurchaseOrderRequest request) {

        if (poRepository.existsByPoNumber(request.getPoNumber())) {
            throw new RuntimeException("PO Number already exists");
        }

        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("Unauthorized access");
        }

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        
        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber(request.getPoNumber())
                .customerName(request.getCustomerName())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .gsm(request.getGsm())
                .deckle(request.getDeckle())
                .status(PoStatus.CREATED)
                .createdBy(user)
                .build();

        PurchaseOrder savedPO = poRepository.save(po);

       
        inventoryService.reserveMaterial(
                request.getProductName(),
                request.getGsm(),
                request.getDeckle(),
                BigDecimal.valueOf(request.getQuantity()),
                "PO",
                savedPO.getId()
        );

        savedPO.setStatus(PoStatus.MATERIAL_RESERVED);
        poRepository.save(savedPO);

        
        JobCard jobCard = jobCardRepository.save(
                JobCard.builder()
                        .jobCardNo(generateJobCardNo(savedPO.getId()))
                        .purchaseOrder(savedPO)
                        .status(JobStatus.CREATED)
                        .barcode("TEMP") 
                        .build()
        );

        jobCard.setBarcode(generateJobCardBarcode(jobCard.getId()));

        jobCardRepository.save(jobCard);

        return mapToResponse(savedPO);
    }

    
    @Override
    @Transactional
    public void approvePo(Long poId, PoApprovalRequest request) {

        PurchaseOrder po = poRepository.findById(poId)
                .orElseThrow(() -> new RuntimeException("PO not found"));

        if (po.getStatus() != PoStatus.MATERIAL_RESERVED) {
            throw new RuntimeException("PO is not pending for approval");
        }

        if (!request.isApproved()) {
            throw new RuntimeException("PO rejected by admin");
        }

        po.setStatus(PoStatus.IN_PRODUCTION);
        poRepository.save(po);

        JobCard jobCard = jobCardRepository
                .findByPurchaseOrder_Id(poId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        jobCard.setStatus(JobStatus.CREATED);
        jobCardRepository.save(jobCard);
    }

    @Override
    public List<PurchaseOrderResponse> getAllPO() {

        return poRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PurchaseOrderResponse getPOById(Long id) {

        PurchaseOrder po = poRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PO not found"));

        return mapToResponse(po);
    }

 
    private PurchaseOrderResponse mapToResponse(PurchaseOrder po) {

        return PurchaseOrderResponse.builder()
                .id(po.getId())
                .poNumber(po.getPoNumber())
                .customerName(po.getCustomerName())
                .productName(po.getProductName())
                .quantity(po.getQuantity())
                .gsm(po.getGsm())
                .deckle(po.getDeckle())
                .status(po.getStatus())
                .createdAt(po.getCreatedAt())
                .build();
    }


    private String generateJobCardNo(Long poId) {
        return "JC-" + poId + "-" + System.currentTimeMillis();
    }


    private String generateJobCardBarcode(Long id) {
        return "JC-" + String.format("%05d", id);
    }
}