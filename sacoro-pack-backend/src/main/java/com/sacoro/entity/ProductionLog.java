package com.sacoro.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "production_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Job Card
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_card_id", nullable = false)
    private JobCard jobCard;

    // ✅ Station (NOT NULL)
    @Enumerated(EnumType.STRING)
    @Column(name = "station", nullable = false)
    private Station station;

    @Column(name = "machine_name", length = 100)
    private String machineName;

    @Column(name = "shift_name", length = 50)
    private String shiftName;

    @Column(name = "input_qty")
    private Integer inputQty;

    @Column(name = "output_qty")
    private Integer outputQty;

    @Column(name = "damaged_qty")
    private Integer damagedQty;

    @Column(name = "production_qty", precision = 10, scale = 2)
    private BigDecimal productionQty;

    @Column(name = "production_date")
    private LocalDateTime productionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator_id")
    private User operator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supervisor_id")
    private User supervisor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(length = 255)
    private String remarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}