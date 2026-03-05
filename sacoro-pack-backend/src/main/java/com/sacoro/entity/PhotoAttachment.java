package com.sacoro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "photo_attachments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhotoAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // PRODUCTION_LOG / QC_REPORT / JOB_CARD
    @Column(nullable = false)
    private String referenceType;

    @Column(nullable = false)
    private Long referenceId;

    @Column(nullable = false)
    private String fileName;

    private String filePath;
    private String fileUrl;
    private String contentType;
    private Long fileSize;

    @ManyToOne
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    private LocalDateTime uploadedAt;
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        uploadedAt = LocalDateTime.now();
        createdAt = LocalDateTime.now();
    }
}