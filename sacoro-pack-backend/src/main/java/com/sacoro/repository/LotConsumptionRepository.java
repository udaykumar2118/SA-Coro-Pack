package com.sacoro.repository;

import com.sacoro.entity.LotConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LotConsumptionRepository extends JpaRepository<LotConsumption, Long> {

    @Query("""
        SELECT 
            l.lotNumber,
            i.materialName,
            j.id,
            j.jobCardNo,
            p.station,
            p.outputQty,
            p.damagedQty,
            q.status,
            d.dispatchedQty
        FROM LotConsumption lc
        JOIN lc.lot l
        JOIN l.inventory i
        LEFT JOIN lc.jobCard j
        LEFT JOIN lc.productionLog p
        LEFT JOIN QcReport q ON q.jobCard.id = j.id
        LEFT JOIN Dispatch d ON d.jobCard.id = j.id
        WHERE l.lotNumber = :lotNumber
    """)
    List<Object[]> getLotTraceability(String lotNumber);
}