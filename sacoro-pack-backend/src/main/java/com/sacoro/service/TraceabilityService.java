package com.sacoro.service;

import com.sacoro.dto.LotTraceabilityResponse;

import java.util.List;

public interface TraceabilityService {

    List<LotTraceabilityResponse> traceLot(String lotNumber);

}