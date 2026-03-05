package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_lots",
       uniqueConstraints = @UniqueConstraint(columnNames = {"inventory_id","lot_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id")
    private Inventory inventory;

    @Column(nullable = false)
    private String lotNumber;

    @Builder.Default
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal availableQty = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal consumedQty = BigDecimal.ZERO;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}