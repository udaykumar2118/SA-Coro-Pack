package com.sacoro.repository;

import com.sacoro.entity.JobCard;
import com.sacoro.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface JobCardRepository extends JpaRepository<JobCard, Long> {

    
    Optional<JobCard> findByBarcode(String barcode);

    List<JobCard> findByStatusNot(JobStatus status);

    Optional<JobCard> findByPurchaseOrder_Id(Long poId);

   
    long countByStatusNot(JobStatus status);

    @Query("""
        SELECT COUNT(j)
        FROM JobCard j
        WHERE j.status = 'COMPLETED'
          AND DATE(j.updatedAt) = CURRENT_DATE
    """)
    long countCompletedToday();

    @Query("""
        SELECT j.status, COUNT(j)
        FROM JobCard j
        WHERE j.status <> 'COMPLETED'
        GROUP BY j.status
    """)
    List<Object[]> getWipByStation();

   
    List<JobCard> findByStatus(JobStatus status);

    long countByStatus(JobStatus status);
}