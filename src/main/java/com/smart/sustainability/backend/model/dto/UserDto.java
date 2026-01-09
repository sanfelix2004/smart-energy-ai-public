package com.smart.sustainability.backend.model.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * DTO utente per trasferimento dati profilo e tipo contratto energia.
 */
@Getter
@Builder
public class UserDto {
    private Long id;
    private String name;
    private String email;

    private String contractType;
}