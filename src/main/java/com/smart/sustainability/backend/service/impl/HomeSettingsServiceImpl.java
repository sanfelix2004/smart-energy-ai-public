package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.BadRequestException;
import com.smart.sustainability.backend.exceptions.NotFoundException;
import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.request.UpdateHomeSettingsRequest;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.service.HomeSettingsService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.HomeSettingsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
/**
 * Gestisce le impostazioni della casa utente.
 * Qui salviamo dove si trova la casa (per il meteo), le caratteristiche
 * dell'impianto
 * fotovoltaico (inclinazione, ecc.) e la potenza del contatore.
 */
public class HomeSettingsServiceImpl implements HomeSettingsService {

    private final HomeSettingsRepository homeSettingsRepository;
    private final UserService userService;
    private final com.smart.sustainability.backend.service.WeatherService weatherService;

    @Override
    public HomeSettingsDto getForCurrentUser() {
        User user = userService.getAuthenticatedUser();

        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        return HomeSettingsMapper.toDto(settings);
    }

    @Override
    public void createDefaultSettings(User user) {

        HomeSettings settings = HomeSettings.builder()
                .user(user)
                .maxPowerKw(Constants.DEFAULT_MAX_POWER_KW)

                .solarEnabled(false)
                .solarPeakKw(Constants.DEFAULT_SOLAR_PEAK_KW)
                .addressCountry(null)
                .addressRegion(null)
                .addressProvince(null)
                .addressCity(null)
                .addressPostalCode(null)
                .solarLatitude(null)
                .solarLongitude(null)
                .solarTiltDegrees(Constants.DEFAULT_TILT)
                .solarAzimuthDegrees(Constants.DEFAULT_AZIMUTH)

                .batteryEnabled(false)
                .batteryCapacityKwh(0.0)
                .batteryChargeLevelKwh(0.0)

                .build();

        homeSettingsRepository.save(settings);
    }

    @Override
    public HomeSettingsDto updateForCurrentUser(UpdateHomeSettingsRequest request) {

        User user = userService.getAuthenticatedUser();

        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (request.getMaxPowerKw() != null) {
            double v = request.getMaxPowerKw();
            if (v <= 0) {
                throw new BadRequestException(Constants.INVALID_MAX_POWER);
            }
            settings.setMaxPowerKw(v);
        }

        boolean addressChanged = false;

        if (request.getAddressCountry() != null) {
            settings.setAddressCountry(request.getAddressCountry().trim());
            addressChanged = true;
        }
        if (request.getAddressRegion() != null) {
            settings.setAddressRegion(request.getAddressRegion().trim());
            addressChanged = true;
        }
        if (request.getAddressProvince() != null) {
            settings.setAddressProvince(request.getAddressProvince().trim());
            addressChanged = true;
        }
        if (request.getAddressCity() != null) {
            settings.setAddressCity(request.getAddressCity().trim());
            addressChanged = true;
        }
        if (request.getAddressPostalCode() != null) {
            settings.setAddressPostalCode(request.getAddressPostalCode().trim());
            addressChanged = true;
        }

        if (addressChanged) {
            if (settings.getAddressCity() != null && !settings.getAddressCity().isBlank() &&
                    settings.getAddressCountry() != null && !settings.getAddressCountry().isBlank()) {

                java.util.Map<String, Double> coords = weatherService.getGeocoding(
                        settings.getAddressCity(),
                        settings.getAddressProvince(),
                        settings.getAddressCountry());

                if (!coords.isEmpty()) {
                    settings.setSolarLatitude(coords.get("lat"));
                    settings.setSolarLongitude(coords.get("lon"));
                } else {
                    settings.setSolarLatitude(null);
                    settings.setSolarLongitude(null);
                }
            }
        }

        if (request.getSolarEnabled() != null) {
            boolean enabled = request.getSolarEnabled();
            if (enabled) {
                if (settings.getSolarLatitude() == null || settings.getSolarLongitude() == null) {
                    throw new BadRequestException(
                            "Impossibile attivare il Fotovoltaico: Indirizzo non valido o non geolocalizzabile.");
                }
            }
            settings.setSolarEnabled(enabled);
        }

        if (request.getSolarPeakKw() != null) {
            double v = request.getSolarPeakKw();
            if (v < 0) {
                throw new BadRequestException(Constants.INVALID_SOLAR_PEAK);
            }
            settings.setSolarPeakKw(v);
        }

        if (request.getSolarTiltDegrees() != null) {
            double tilt = request.getSolarTiltDegrees();
            if (tilt < Constants.MIN_TILT || tilt > Constants.MAX_TILT) {
                throw new BadRequestException(Constants.INVALID_SOLAR_TILT);
            }
            settings.setSolarTiltDegrees(tilt);
        }

        if (request.getSolarAzimuthDegrees() != null) {
            double az = request.getSolarAzimuthDegrees();
            if (az < Constants.MIN_AZIMUTH || az > Constants.MAX_AZIMUTH) {
                throw new BadRequestException(Constants.INVALID_SOLAR_AZIMUTH);
            }
            settings.setSolarAzimuthDegrees(az);
        }

        if (request.getBatteryEnabled() != null) {
            settings.setBatteryEnabled(request.getBatteryEnabled());
        }

        if (request.getBatteryCapacityKwh() != null) {
            double v = request.getBatteryCapacityKwh();
            if (v < 0) {
                throw new BadRequestException(Constants.INVALID_BATTERY_CAPACITY);
            }

            settings.setBatteryCapacityKwh(v);

            if (settings.getBatteryChargeLevelKwh() > v) {
                settings.setBatteryChargeLevelKwh(v);
            }
        }

        homeSettingsRepository.save(settings);
        return HomeSettingsMapper.toDto(settings);
    }
}
