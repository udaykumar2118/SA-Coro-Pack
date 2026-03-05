package com.sacoro.service;

import com.sacoro.dto.QcRequest;

public interface QcService {

    void inspect(Long jobCardId, QcRequest request);
}