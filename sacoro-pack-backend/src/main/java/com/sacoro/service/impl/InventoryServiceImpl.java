package com.sacoro.service.impl;

import com.sacoro.dto.InventoryResponse;
import com.sacoro.dto.InventorySummaryResponse;
import com.sacoro.dto.MaterialInwardRequest;
import com.sacoro.entity.*;
import com.sacoro.repository.InventoryRepository;
import com.sacoro.repository.InventoryTransactionRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.InventoryService;
import com.sacoro.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    private User getLoggedInUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    
    private String generateBarcode(Long id) {
        return "MAT-" + String.format("%05d", id);
    }

 
    @Override
    @Transactional
    public InventoryResponse materialInward(MaterialInwardRequest request) {

        if (request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        Inventory inventory = inventoryRepository
                .findByMaterialNameIgnoreCaseAndGsmAndDeckle(
                        request.getMaterialName(),
                        request.getGsm(),
                        request.getDeckle()
                )
                .orElseGet(() -> {

                    Inventory newInventory = inventoryRepository.save(
                            Inventory.builder()
                                    .materialName(request.getMaterialName())
                                    .gsm(request.getGsm())
                                    .deckle(request.getDeckle())
                                    .unit(request.getUnit())
                                    .currentStock(BigDecimal.ZERO)
                                    .reservedStock(BigDecimal.ZERO)
                                    .minStockLevel(BigDecimal.valueOf(100))
                                    .barcode("TEMP")
                                    .build()
                    );

                    newInventory.setBarcode(generateBarcode(newInventory.getId()));

                    return inventoryRepository.save(newInventory);
                });

        inventory.setCurrentStock(
                inventory.getCurrentStock().add(request.getQuantity())
        );

        inventoryRepository.save(inventory);

        checkLowStockAndNotify(inventory);

        InventoryTransaction tx = InventoryTransaction.builder()
                .inventory(inventory)
                .transactionType(TransactionType.IN)
                .quantity(request.getQuantity())
                .referenceType("GRN")
                .referenceId(inventory.getId())
                .remarks(
                        request.getRemarks() != null
                                ? request.getRemarks()
                                : "Material inward"
                )
                .createdBy(getLoggedInUser())
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(tx);

        return mapToResponse(inventory);
    }

    @Override
    @Transactional
    public void reserveMaterial(String materialName,
                                Integer gsm,
                                Integer deckle,
                                BigDecimal qty,
                                String referenceType,
                                Long referenceId) {

        Inventory inv = inventoryRepository
                .findByMaterialNameIgnoreCaseAndGsmAndDeckle(materialName, gsm, deckle)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        if (inv.getAvailableStock().compareTo(qty) < 0) {
            throw new RuntimeException("Insufficient available stock");
        }

        inv.setReservedStock(inv.getReservedStock().add(qty));

        inventoryRepository.save(inv);

        InventoryTransaction tx = InventoryTransaction.builder()
                .inventory(inv)
                .transactionType(TransactionType.ADJUST)
                .quantity(qty)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .remarks("Material reserved for PO")
                .createdBy(getLoggedInUser())
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(tx);
    }


    @Override
    @Transactional
    public void consumeReservedMaterial(String materialName,
                                        Integer gsm,
                                        Integer deckle,
                                        BigDecimal quantity,
                                        String referenceType,
                                        Long referenceId) {

        Inventory inventory = inventoryRepository
                .findByMaterialNameIgnoreCaseAndGsmAndDeckle(
                        materialName, gsm, deckle)
                .orElseThrow(() -> new RuntimeException("Material not found"));

        if (inventory.getReservedStock().compareTo(quantity) < 0) {
            throw new RuntimeException("Insufficient reserved stock");
        }

        inventory.setReservedStock(
                inventory.getReservedStock().subtract(quantity)
        );

        inventory.setCurrentStock(
                inventory.getCurrentStock().subtract(quantity)
        );

        inventoryRepository.save(inventory);

        checkLowStockAndNotify(inventory);

        InventoryTransaction tx = InventoryTransaction.builder()
                .inventory(inventory)
                .transactionType(TransactionType.OUT)
                .quantity(quantity)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .remarks("Material consumed in production")
                .createdBy(getLoggedInUser())
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(tx);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryDashboard() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

   
    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockMaterials() {

        return inventoryRepository.findAll()
                .stream()
                .filter(inv ->
                        inv.getAvailableStock()
                                .compareTo(inv.getMinStockLevel()) <= 0
                )
                .map(this::mapToResponse)
                .toList();
    }

   
    @Override
    @Transactional(readOnly = true)
    public InventorySummaryResponse getInventorySummary() {

        long totalMaterials = inventoryRepository.count();

        long lowStock = inventoryRepository.findAll()
                .stream()
                .filter(inv ->
                        inv.getAvailableStock()
                                .compareTo(inv.getMinStockLevel()) <= 0
                )
                .count();

        BigDecimal totalStock = inventoryRepository.getTotalStock();

        return InventorySummaryResponse.builder()
                .totalMaterials(totalMaterials)
                .lowStockCount(lowStock)
                .totalStock(totalStock)
                .build();
    }

   
    private InventoryResponse mapToResponse(Inventory inv) {

        BigDecimal available = inv.getAvailableStock();

        boolean isLow =
                available.compareTo(inv.getMinStockLevel()) <= 0;

        return InventoryResponse.builder()
                .id(inv.getId())
                .materialName(inv.getMaterialName())
                .gsm(inv.getGsm())
                .deckle(inv.getDeckle())
                .currentStock(inv.getCurrentStock())
                .reservedStock(inv.getReservedStock())
                .availableStock(available)
                .minStockLevel(inv.getMinStockLevel())
                .unit(inv.getUnit())
                .lowStock(isLow)
                .build();
    }

  
    private void checkLowStockAndNotify(Inventory inventory) {

        if (inventory.getMinStockLevel() != null
                && inventory.getAvailableStock()
                .compareTo(inventory.getMinStockLevel()) <= 0) {

            notificationService.notifyLowStock(inventory.getMaterialName());
        }
    }
}