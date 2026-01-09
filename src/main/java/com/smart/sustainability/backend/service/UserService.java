package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.UserDto;
import com.smart.sustainability.backend.model.dto.request.UpdateUserRequest;
import com.smart.sustainability.backend.model.entity.User;

public interface UserService {

    User findByEmail(String email);

    User save(User user);

    User getAuthenticatedUser();

    UserDto getCurrentUserDto();

    UserDto updateUser(UpdateUserRequest request);
}
