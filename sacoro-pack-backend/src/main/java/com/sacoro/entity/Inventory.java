package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String materialName;

    private Integer gsm;
    private Integer deckle;
    
    @Column(nullable = false, unique = true, length = 120)
    private String barcode;

    // total stock
    @Column(name = "current_stock", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal currentStock = BigDecimal.ZERO;

    // 🔥 reserved stock
    @Column(name = "reserved_stock", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal reservedStock = BigDecimal.ZERO;

    private String unit;

    @Column(name = "min_stock_level", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal minStockLevel = BigDecimal.ZERO;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        if (currentStock == null) currentStock = BigDecimal.ZERO;
        if (reservedStock == null) reservedStock = BigDecimal.ZERO;
        if (minStockLevel == null) minStockLevel = BigDecimal.ZERO;
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ✅ available stock helper
    public BigDecimal getAvailableStock() {
        return currentStock.subtract(reservedStock);
    }
}