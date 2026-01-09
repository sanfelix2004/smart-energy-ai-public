package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.request.UpdateHomeSettingsRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

public interface HomeSettingsController {

    @GetMapping
    ResponseEntity<HomeSettingsDto> getMyHomeSettings();

    @PatchMapping
    ResponseEntity<HomeSettingsDto> updateMyHomeSettings(@RequestBody UpdateHomeSettingsRequest request);
}