package com.sacoro.service.impl;

import com.sacoro.dto.LotTraceabilityResponse;
import com.sacoro.repository.LotConsumptionRepository;
import com.sacoro.service.TraceabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TraceabilityServiceImpl implements TraceabilityService {

    private final LotConsumptionRepository lotConsumptionRepository;

    @Override
    public List<LotTraceabilityResponse> traceLot(String lotNumber) {

        List<Object[]> rows = lotConsumptionRepository.getLotTraceability(lotNumber);

        return rows.stream().map(r -> {

            return LotTraceabilityResponse.builder()
                    .lotNumber((String) r[0])
                    .materialName((String) r[1])
                    .jobCardId(r[2] == null ? null : ((Number) r[2]).longValue())
                    .jobCardNo((String) r[3])
                    .station(r[4] == null ? null : r[4].toString())
                    .outputQty(r[5] == null ? null : ((Number) r[5]).intValue())
                    .damagedQty(r[6] == null ? null : ((Number) r[6]).intValue())
                    .qcStatus(r[7] == null ? null : r[7].toString())
                    .dispatchedQty(r[8] == null ? null : ((Number) r[8]).intValue())
                    .build();

        }).toList();
    }
}