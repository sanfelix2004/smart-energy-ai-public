package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.BadRequestException;
import com.smart.sustainability.backend.exceptions.UnauthorizedException;
import com.smart.sustainability.backend.model.dto.request.LoginRequest;
import com.smart.sustainability.backend.model.dto.request.RegisterRequest;
import com.smart.sustainability.backend.model.dto.response.AuthResponse;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.service.AuthService;
import com.smart.sustainability.backend.service.HomeSettingsService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.config.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
/**
 * Gestisce l'autenticazione degli utenti.
 * Si occupa del login, della registrazione e della generazione dei token JWT
 * per proteggere le API.
 */
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final HomeSettingsService homeSettingsService;

    @Override
    public AuthResponse register(RegisterRequest request) {

        if (userService.findByEmail(request.getEmail()) != null) {
            throw new BadRequestException(Constants.EMAIL_ALREADY_EXISTS);
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        User savedUser = userService.save(user);

        homeSettingsService.createDefaultSettings(savedUser);

        return new AuthResponse(jwtUtil.generateToken(savedUser.getEmail()));
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userService.findByEmail(request.getEmail());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException(Constants.INVALID_CREDENTIALS);
        }

        return new AuthResponse(jwtUtil.generateToken(user.getEmail()));
    }
}
