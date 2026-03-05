package com.sacoro.service.impl;

import com.sacoro.entity.*;
import com.sacoro.repository.JobCardRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.InventoryService;
import com.sacoro.service.JobCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobCardServiceImpl implements JobCardService {

    private final JobCardRepository jobCardRepository;
    private final InventoryService inventoryService;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void startProduction(Long jobCardId) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        if (jobCard.getStatus() != JobStatus.CREATED) {
            throw new RuntimeException("Production already started");
        }

        PurchaseOrder po = jobCard.getPurchaseOrder();

        // consume reserved inventory
        inventoryService.consumeReservedMaterial(
                po.getProductName(),
                po.getGsm(),
                po.getDeckle(),
                BigDecimal.valueOf(po.getQuantity()),
                "JOB_CARD",
                jobCard.getId()
        );

        jobCard.setStatus(JobStatus.STATION1);

        jobCardRepository.save(jobCard);
    }

    
    @Override
    @Transactional
    public void moveToNextStation(Long jobCardId) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        JobStatus nextStatus = getNextStatus(jobCard.getStatus());

        jobCard.setStatus(nextStatus);

        jobCardRepository.save(jobCard);
    }

    @Override
    @Transactional
    public void assignSupervisor(Long jobCardId, Long supervisorId) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        User supervisor = userRepository.findById(supervisorId)
                .orElseThrow(() -> new RuntimeException("Supervisor not found"));

        if (supervisor.getRole() != Role.SUPERVISOR) {
            throw new RuntimeException("User is not a supervisor");
        }

        jobCard.setAssignedSupervisor(supervisor);

        jobCardRepository.save(jobCard);
    }

    @Override
    public List<JobCard> getAllJobCards() {
        return jobCardRepository.findAll();
    }

    @Override
    public List<JobCard> getRunningJobs() {
        return jobCardRepository.findByStatusNot(JobStatus.COMPLETED);
    }

    private JobStatus getNextStatus(JobStatus current) {

        return switch (current) {
            case CREATED -> throw new RuntimeException("Start production first");
            case STATION1 -> JobStatus.STATION2;
            case STATION2 -> JobStatus.STATION3;
            case STATION3 -> JobStatus.QC;
            case QC -> JobStatus.DISPATCH;
            case DISPATCH -> JobStatus.COMPLETED;
            case COMPLETED -> throw new RuntimeException("Job already completed");
        };
    }
}