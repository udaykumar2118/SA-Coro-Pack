package com.sacoro.service.impl;

import com.sacoro.dto.CreateDispatchRequest;
import com.sacoro.dto.TraceabilityResponse;
import com.sacoro.entity.*;
import com.sacoro.repository.*;
import com.sacoro.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DispatchServiceImpl implements DispatchService {

    private final DispatchRepository dispatchRepository;
    private final JobCardRepository jobCardRepository;
    private final UserRepository userRepository;
    private final ProductionLogRepository productionLogRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    // =========================================================
    // ✅ DISPATCH (ERP SAFE)
    // =========================================================
    @Override
    @Transactional
    public void dispatch(Long jobCardId, CreateDispatchRequest request) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        if (jobCard.getStatus() != JobStatus.DISPATCH) {
            throw new RuntimeException("Job is not ready for dispatch");
        }

        // ✅ produced quantity validation
        int producedQty = productionLogRepository
                .findByJobCardId(jobCardId)
                .stream()
                .mapToInt(pl -> pl.getOutputQty() != null ? pl.getOutputQty() : 0)
                .sum();

        if (request.getDispatchedQty() == null || request.getDispatchedQty() <= 0) {
            throw new RuntimeException("Invalid dispatch quantity");
        }

        if (request.getDispatchedQty() > producedQty) {
            throw new RuntimeException("Dispatch qty exceeds produced qty");
        }

        // ✅ logged-in dispatch user
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User dispatchUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Dispatch user not found"));

        Dispatch dispatch = Dispatch.builder()
                .jobCard(jobCard)
                .dispatchUserId(dispatchUser.getId())
                .dispatchedQty(request.getDispatchedQty())
                .vehicleNo(request.getVehicleNo())
                .invoiceNo(request.getInvoiceNo())
                .status(DispatchStatus.DISPATCHED)
                .build();

        dispatchRepository.save(dispatch);

        // ✅ update job status
        jobCard.setStatus(JobStatus.COMPLETED);
        jobCardRepository.save(jobCard);

        // ✅ update PO status
        PurchaseOrder po = jobCard.getPurchaseOrder();
        po.setStatus(PoStatus.DISPATCHED);
        purchaseOrderRepository.save(po);
    }

    // =========================================================
    // ✅ TRACEABILITY (PO → DELIVERY)
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public TraceabilityResponse getTraceability(Long jobCardId) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        PurchaseOrder po = jobCard.getPurchaseOrder();

        int producedQty = productionLogRepository
                .findByJobCardId(jobCardId)
                .stream()
                .mapToInt(pl -> pl.getOutputQty() != null ? pl.getOutputQty() : 0)
                .sum();

        Dispatch dispatch = dispatchRepository
                .findTopByJobCard_IdOrderByCreatedAtDesc(jobCardId)
                .orElse(null);

        return TraceabilityResponse.builder()
                .poNumber(po.getPoNumber())
                .customerName(po.getCustomerName())
                .jobCardNo(jobCard.getJobCardNo())
                .jobStatus(jobCard.getStatus().name())
                .producedQty(producedQty)
                .dispatchedQty(dispatch != null ? dispatch.getDispatchedQty() : 0)
                .vehicleNo(dispatch != null ? dispatch.getVehicleNo() : null)
                .invoiceNo(dispatch != null ? dispatch.getInvoiceNo() : null)
                .dispatchDate(dispatch != null ? dispatch.getDispatchDate() : null)
                .build();
    }
}