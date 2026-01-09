package com.smart.sustainability.backend.model.dto.request;

import lombok.Data;

@Data
public class UpdateUserRequest {

    private String name;
    private String email;

    private String contractType;

    private String currentPassword;
    private String newPassword;
}