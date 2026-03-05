package com.sacoro.dto;

import com.sacoro.entity.Role;
import com.sacoro.entity.Status;
import lombok.Data;

@Data
public class UpdateUserRequest {

    private String name;
    private Role role;
    private Status status;
}