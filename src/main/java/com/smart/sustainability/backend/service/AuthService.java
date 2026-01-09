package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.request.RegisterRequest;
import com.smart.sustainability.backend.model.dto.request.LoginRequest;
import com.smart.sustainability.backend.model.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
