package com.sacoro.repository;

import com.sacoro.entity.ProductionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductionLogRepository extends JpaRepository<ProductionLog, Long> {

    // =========================================================
    // BOTTLENECK ANALYTICS
    // =========================================================
    @Query("""
        SELECT 
            p.station,
            COUNT(p),
            SUM(p.outputQty),
            SUM(p.damagedQty)
        FROM ProductionLog p
        GROUP BY p.station
    """)
    List<Object[]> getBottleneckAnalytics();


    // =========================================================
    // MACHINE ANALYTICS
    // =========================================================
    @Query("""
        SELECT 
            p.machineName,
            COUNT(p),
            SUM(p.outputQty),
            SUM(p.damagedQty)
        FROM ProductionLog p
        WHERE p.machineName IS NOT NULL
        GROUP BY p.machineName
    """)
    List<Object[]> getMachineAnalytics();


    // =========================================================
    // TODAY PRODUCTION
    // =========================================================
    @Query("""
        SELECT COALESCE(SUM(p.outputQty),0)
        FROM ProductionLog p
        WHERE DATE(p.productionDate) = CURRENT_DATE
    """)
    BigDecimal getTodayProduction();


    // =========================================================
    // TIMELINE SUPPORT
    // =========================================================
    List<ProductionLog> findByJobCardId(Long jobCardId);

}