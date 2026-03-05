package com.sacoro.dto;

import com.sacoro.entity.Role;
import lombok.Data;

@Data
public class CreateUserRequest {

    private String name;
    private String email;
    private String password;
    private Role role;
}