package com.sacoro.repository;

import com.sacoro.entity.QcReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QcReportRepository extends JpaRepository<QcReport, Long> {
}