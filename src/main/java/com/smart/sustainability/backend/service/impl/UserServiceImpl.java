package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.BadRequestException;
import com.smart.sustainability.backend.exceptions.UnauthorizedException;
import com.smart.sustainability.backend.model.dto.UserDto;
import com.smart.sustainability.backend.model.dto.request.UpdateUserRequest;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.UserRepository;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.UserMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
/**
 * Gestione degli utenti.
 * Permette di creare nuovi profili, cercare utenti esistenti e gestire le loro
 * informazioni di base nel database.
 */
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User findByEmail(String email) {
        return repo.findByEmail(email).orElse(null);
    }

    @Override
    public User save(User user) {
        return repo.save(user);
    }

    @Override
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException(Constants.UNAUTHORIZED);
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof User u) {
            return u;
        }

        throw new UnauthorizedException(Constants.UNAUTHORIZED);
    }

    @Override
    public UserDto getCurrentUserDto() {
        return UserMapper.toDto(getAuthenticatedUser());
    }

    @Override
    public UserDto updateUser(UpdateUserRequest req) {

        User user = getAuthenticatedUser();

        if (req.getName() != null && !req.getName().isBlank()) {
            user.setName(req.getName());
        }

        if (req.getEmail() != null && !req.getEmail().isBlank()) {

            if (!req.getEmail().equals(user.getEmail()) &&
                    repo.existsByEmail(req.getEmail())) {
                throw new BadRequestException(Constants.EMAIL_ALREADY_EXISTS);
            }

            user.setEmail(req.getEmail());
        }

        if (req.getContractType() != null) {
            user.setContractType(req.getContractType());
        }

        if (req.getCurrentPassword() != null && req.getNewPassword() != null) {

            if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
                throw new UnauthorizedException(Constants.INVALID_CREDENTIALS);
            }

            user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        }

        repo.save(user);

        return UserMapper.toDto(user);
    }
}
