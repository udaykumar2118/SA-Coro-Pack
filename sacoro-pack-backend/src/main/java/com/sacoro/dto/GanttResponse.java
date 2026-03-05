package com.sacoro.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GanttResponse {

    private Long jobCardId;

    private String jobCardNo;

    private String station;

    private String machine;

    private LocalDateTime plannedStart;
    private LocalDateTime plannedEnd;

    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;

    private String status;

}