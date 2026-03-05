package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "qc_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QcReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_card_id", nullable = false)
    private JobCard jobCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qc_user_id", nullable = false)
    private User qcUser;

    @Column(name = "checked_qty")
    private Integer checkedQty;

    @Column(name = "passed_qty")
    private Integer passedQty;

    @Column(name = "rejected_qty")
    private Integer rejectedQty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QcStatus status;

    private String remarks;

    @Column(name = "inspected_at")
    private LocalDateTime inspectedAt;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        if (inspectedAt == null) {
            inspectedAt = LocalDateTime.now();
        }
    }
}