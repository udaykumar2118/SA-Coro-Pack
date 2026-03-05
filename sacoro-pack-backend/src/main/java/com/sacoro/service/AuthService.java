package com.sacoro.service;

import com.sacoro.dto.LoginRequest;
import com.sacoro.dto.LoginResponse;
import com.sacoro.dto.RegisterRequest;
import com.sacoro.dto.UserResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UserResponse register(RegisterRequest request);
}