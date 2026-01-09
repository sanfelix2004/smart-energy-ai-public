package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.HomeSettingsController;
import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.request.UpdateHomeSettingsRequest;
import com.smart.sustainability.backend.service.HomeSettingsService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(Constants.SETTINGS_BASE_PATH + Constants.HOME_SETTINGS_PATH)
/**
 * Controller per le impostazioni.
 * Permette di leggere e modificare i dati della casa (città, potenza contatore)
 * e dell'impianto solare (attivazione, potenza picco) dal pannello
 * impostazioni.
 */
public class HomeSettingsControllerImpl implements HomeSettingsController {

    private final HomeSettingsService homeSettingsService;

    @Override
    @GetMapping
    public ResponseEntity<HomeSettingsDto> getMyHomeSettings() {
        return ResponseEntity.ok(homeSettingsService.getForCurrentUser());
    }

    @Override
    @PatchMapping
    public ResponseEntity<HomeSettingsDto> updateMyHomeSettings(@RequestBody UpdateHomeSettingsRequest request) {
        return ResponseEntity.ok(homeSettingsService.updateForCurrentUser(request));
    }
}
