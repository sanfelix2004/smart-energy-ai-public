package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.UserDto;
import com.smart.sustainability.backend.model.dto.request.UpdateUserRequest;

public interface UserController {
    UserDto getCurrentUser();
    UserDto updateUser(UpdateUserRequest request);
}
