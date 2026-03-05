package com.sacoro.service.impl;

import com.sacoro.dto.QcRequest;
import com.sacoro.entity.*;
import com.sacoro.repository.JobCardRepository;
import com.sacoro.repository.QcReportRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.QcService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class QcServiceImpl implements QcService {

    private final JobCardRepository jobCardRepository;
    private final QcReportRepository qcReportRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void inspect(Long jobCardId, QcRequest request) {

        JobCard jobCard = jobCardRepository.findById(jobCardId)
                .orElseThrow(() -> new RuntimeException("Job card not found"));

        if (jobCard.getStatus() != JobStatus.QC &&
            jobCard.getStatus() != JobStatus.STATION3) {
            throw new RuntimeException("Job is not ready for QC");
        }

        // ✅ logged-in QC user
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        User qcUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("QC user not found"));

        // ✅ determine status
        QcStatus qcStatus =
                (request.getRejectedQty() != null && request.getRejectedQty() > 0)
                        ? QcStatus.FAIL
                        : QcStatus.PASS;

        QcReport report = QcReport.builder()
                .jobCard(jobCard)
                .qcUser(qcUser)
                .checkedQty(request.getCheckedQty())
                .passedQty(request.getPassedQty())
                .rejectedQty(request.getRejectedQty())
                .status(qcStatus)
                .remarks(request.getRemarks())
                .inspectedAt(LocalDateTime.now())
                .build();

        qcReportRepository.save(report);

        // ✅ move to dispatch stage
        jobCard.setStatus(JobStatus.DISPATCH);
        jobCardRepository.save(jobCard);
    }
}