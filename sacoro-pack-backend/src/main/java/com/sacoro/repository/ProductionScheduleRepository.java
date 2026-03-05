package com.sacoro.repository;

import com.sacoro.entity.ProductionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductionScheduleRepository
        extends JpaRepository<ProductionSchedule, Long> {

    List<ProductionSchedule> findByJobCard_Id(Long jobCardId);

}