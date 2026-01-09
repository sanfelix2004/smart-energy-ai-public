package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.request.UpdateHomeSettingsRequest;
import com.smart.sustainability.backend.model.entity.User;

public interface HomeSettingsService {

    HomeSettingsDto getForCurrentUser();

    HomeSettingsDto updateForCurrentUser(UpdateHomeSettingsRequest request);

    void createDefaultSettings(User user);
}