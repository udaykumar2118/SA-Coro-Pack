package com.sacoro.repository;

import com.sacoro.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
	Optional<Inventory> findByBarcode(String barcode);

	Optional<Inventory> findByMaterialNameIgnoreCaseAndGsmAndDeckle(
            String materialName,
            Integer gsm,
            Integer deckle
    );

    long countByCurrentStockLessThanEqual(BigDecimal minStockLevel);

    @Query("""
        SELECT COALESCE(SUM(i.currentStock),0)
        FROM Inventory i
    """)
    BigDecimal getTotalStock();
}