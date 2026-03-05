package com.sacoro.repository;

import com.sacoro.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository
        extends JpaRepository<InventoryTransaction, Long> {

    // ✅ FIXED — use inventory (entity field name)
    List<InventoryTransaction> findByInventory_Id(Long inventoryId);

    List<InventoryTransaction> findByReferenceTypeAndReferenceId(
            String referenceType,
            Long referenceId
    );
}