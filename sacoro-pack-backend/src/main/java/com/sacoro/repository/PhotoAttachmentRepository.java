package com.sacoro.repository;

import com.sacoro.entity.PhotoAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoAttachmentRepository
        extends JpaRepository<PhotoAttachment, Long> {

    List<PhotoAttachment> findByReferenceTypeAndReferenceId(
            String referenceType,
            Long referenceId);
}