package com.smart.sustainability.backend.utils;

import com.smart.sustainability.backend.model.dto.UserDto;
import com.smart.sustainability.backend.model.entity.User;

public class UserMapper {

    public static UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contractType(user.getContractType())
                .build();
    }
}