package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.AuthController;
import com.smart.sustainability.backend.model.dto.request.LoginRequest;
import com.smart.sustainability.backend.model.dto.request.RegisterRequest;
import com.smart.sustainability.backend.model.dto.response.AuthResponse;
import com.smart.sustainability.backend.service.AuthService;
import com.smart.sustainability.backend.utils.Constants;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

/**
 * Controller per l'autenticazione.
 * Gestisce le chiamate HTTP per il login e la registrazione.
 * Restituisce il token JWT se le credenziali sono giuste.
 */
@RestController
@RequestMapping(Constants.AUTH_BASE_PATH)
@RequiredArgsConstructor
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;

    @PostMapping(Constants.REGISTER_PATH)
    @Override
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping(Constants.LOGIN_PATH)
    @Override
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
