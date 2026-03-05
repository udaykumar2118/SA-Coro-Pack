package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to inventory item
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Inventory inventory;

    // Transaction type (IN, OUT, ADJUST)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    // Quantity moved
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal quantity;

    // Reference to PO / JobCard / Dispatch etc
    private String referenceType;

    private Long referenceId;

    private String remarks;

    // Who performed the transaction
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    private LocalDateTime createdAt;

    // Auto timestamp
    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}