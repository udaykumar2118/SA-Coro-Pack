package com.sacoro.service;

import com.sacoro.entity.JobCard;

import java.util.List;

public interface JobCardService {

    void startProduction(Long jobCardId);

    void moveToNextStation(Long jobCardId);
    
    void assignSupervisor(Long jobCardId, Long supervisorId);

    List<JobCard> getAllJobCards();

    List<JobCard> getRunningJobs(); // 🔥 NEW
}