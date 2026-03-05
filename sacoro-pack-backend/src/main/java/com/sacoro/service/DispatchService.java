package com.sacoro.service;

import com.sacoro.dto.CreateDispatchRequest;
import com.sacoro.dto.TraceabilityResponse;

public interface DispatchService {

    void dispatch(Long jobCardId, CreateDispatchRequest request);

    TraceabilityResponse getTraceability(Long jobCardId);
}