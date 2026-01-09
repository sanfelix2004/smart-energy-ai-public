package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.SolarEnergyException;
import com.smart.sustainability.backend.exceptions.NotFoundException;
import com.smart.sustainability.backend.exceptions.PhotovoltaicNotEnabledException;
import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.repository.SolarEnergyReadingRepository;
import com.smart.sustainability.backend.service.SolarEnergyService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.SolarEnergyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
/**
 * Gestisce le letture grezze dei pannelli solari.
 * Si occupa di salvare nel database quanta energia viene prodotta istante per
 * istante
 * dai pannelli fotovoltaici simulati.
 */
public class SolarEnergyServiceImpl implements SolarEnergyService {

    private final SolarEnergyReadingRepository repository;
    private final UserService userService;
    private final HomeSettingsRepository homeSettingsRepository;

    @Override
    public List<SolarEnergyReadingDto> getRangeForCurrentUser(
            LocalDateTime from,
            LocalDateTime to) {

        if (from == null || to == null || !from.isBefore(to)) {
            throw new SolarEnergyException(Constants.SOLAR_INVALID_RANGE);
        }

        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }

        List<SolarEnergyReadingDto> result = repository
                .findByUserAndTimestampBetweenOrderByTimestampAsc(user, from, to)
                .stream()
                .map(SolarEnergyMapper::toDto)
                .toList();

        if (result.isEmpty()) {
        }

        return result;
    }
}
