package com.sacoro.repository;

import com.sacoro.entity.Dispatch;
import com.sacoro.entity.DispatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DispatchRepository extends JpaRepository<Dispatch, Long> {

    List<Dispatch> findByStatus(DispatchStatus status);

    List<Dispatch> findByJobCard_Id(Long jobCardId);

    // 🔥 NEW — required for traceability
    Optional<Dispatch> findTopByJobCard_IdOrderByCreatedAtDesc(Long jobCardId);
}