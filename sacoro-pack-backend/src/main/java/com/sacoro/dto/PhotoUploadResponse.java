package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PhotoUploadResponse {

    private Long id;
    private String fileName;
    private String fileUrl;
    private String referenceType;
    private Long referenceId;
}