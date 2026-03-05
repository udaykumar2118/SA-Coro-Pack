package com.sacoro.dto;

import com.sacoro.entity.Role;
import com.sacoro.entity.Status;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private Status status;
}