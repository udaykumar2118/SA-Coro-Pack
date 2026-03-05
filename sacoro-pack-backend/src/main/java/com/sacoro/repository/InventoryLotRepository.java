package com.sacoro.repository;

import com.sacoro.entity.InventoryLot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryLotRepository extends JpaRepository<InventoryLot, Long> {

    List<InventoryLot> findByInventory_Id(Long inventoryId);

    Optional<InventoryLot> findByInventory_IdAndLotNumber(Long inventoryId, String lotNumber);
}