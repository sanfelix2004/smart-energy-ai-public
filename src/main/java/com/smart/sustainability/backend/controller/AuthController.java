package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.request.LoginRequest;
import com.smart.sustainability.backend.model.dto.request.RegisterRequest;
import com.smart.sustainability.backend.model.dto.response.AuthResponse;
import org.springframework.http.ResponseEntity;

public interface AuthController {
    ResponseEntity<AuthResponse> register(RegisterRequest request);
    ResponseEntity<AuthResponse> login(LoginRequest request);
}
