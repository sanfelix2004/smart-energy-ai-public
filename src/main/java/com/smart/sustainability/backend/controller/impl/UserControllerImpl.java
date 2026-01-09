package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.UserController;
import com.smart.sustainability.backend.model.dto.UserDto;
import com.smart.sustainability.backend.model.dto.request.UpdateUserRequest;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;

import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

/**
 * REST API profilo utente: get/update dati utente autenticato.
 */
@RestController
@RequiredArgsConstructor
/**
 * Controller Utente.
 * Gestisce l'aggiornamento del profilo e il recupero delle informazioni
 * dell'utente loggato.
 */
@RequestMapping(Constants.USER_BASE_PATH)
public class UserControllerImpl implements UserController {

    private final UserService userService;

    // The constructor is no longer strictly necessary with
    // @RequiredArgsConstructor,
    // but keeping it as per the instruction's implicit scope.
    // If the goal was to remove boilerplate, this constructor would be removed.

    @GetMapping(Constants.ME_PATH)
    public UserDto getCurrentUser() {
        return userService.getCurrentUserDto();
    }

    @PatchMapping(Constants.UPDATE_PATH)
    public UserDto updateUser(@RequestBody UpdateUserRequest request) {
        return userService.updateUser(request);
    }
}
