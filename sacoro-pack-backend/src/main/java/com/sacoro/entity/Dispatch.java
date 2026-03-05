package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dispatches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dispatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "job_card_id")
    private JobCard jobCard;

    @Column(name = "dispatch_user_id")
    private Long dispatchUserId;

    private Integer dispatchedQty;

    private String vehicleNo;

    private String invoiceNo;

    private LocalDateTime dispatchDate;

    @Enumerated(EnumType.STRING)
    private DispatchStatus status;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        dispatchDate = LocalDateTime.now();
    }
}