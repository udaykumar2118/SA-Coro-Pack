package com.sacoro.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScanResponse {

private String type; 
private Long id;
private String name;
private String status;

}
