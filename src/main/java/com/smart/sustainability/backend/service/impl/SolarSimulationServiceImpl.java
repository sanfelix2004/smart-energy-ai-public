package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.PhotovoltaicNotEnabledException;
import com.smart.sustainability.backend.exceptions.NotFoundException;

import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.SolarEnergyReading;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.repository.SolarEnergyReadingRepository;
import com.smart.sustainability.backend.service.SolarSimulationService;
import com.smart.sustainability.backend.service.WeatherService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.SolarEnergyMapper;
import com.smart.sustainability.backend.utils.SolarUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
/**
 * Motore di simulazione del fotovoltaico.
 * Usato quando non abbiamo sensori reali collegati: genera dati realistici di
 * produzione
 * basandosi sull'orario, la stagione e il meteo simulato.
 */
@Slf4j
public class SolarSimulationServiceImpl implements SolarSimulationService {

    private final UserService userService;
    private final HomeSettingsRepository homeSettingsRepository;
    private final SolarEnergyReadingRepository solarEnergyReadingRepository;
    private final WeatherService weatherService;

    @Override
    public SolarEnergyReadingDto simulateCurrentProduction() {

        User user = userService.getAuthenticatedUser();

        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }

        LocalDateTime now = LocalDateTime.now();

        var latestOpt = solarEnergyReadingRepository.findTopByUserOrderByTimestampDesc(user);
        if (latestOpt.isPresent()) {
            SolarEnergyReading latest = latestOpt.get();
            if (latest.getTimestamp().plusMinutes(Constants.SIMULATION_CACHE_MINUTES).isAfter(now)) {
                return SolarEnergyMapper.toDto(latest);
            }
        }

        Map<String, Object> weatherData = weatherService.getCurrentWeather(
                settings.getSolarLatitude(), settings.getSolarLongitude());

        int cloudCover = 20;
        if (!weatherData.isEmpty() && weatherData.containsKey("current")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) weatherData.get("current");
            cloudCover = ((Number) current.get("cloud_cover")).intValue();
        }

        double powerKw = SolarUtils.calculateProduction(
                settings.getSolarPeakKw(),
                now,
                cloudCover);

        SolarEnergyReading entity = SolarEnergyReading.builder()
                .user(user)
                .timestamp(now)
                .powerKw(powerKw)
                .energyKwh(powerKw * Constants.ENERGY_FACTOR_15MIN)
                .simulated(true)
                .build();

        solarEnergyReadingRepository.save(entity);

        return SolarEnergyMapper.toDto(entity);
    }

    @Override
    public List<SolarEnergyReadingDto> simulateNext24Hours() {

        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }

        Map<String, Object> forecastData = weatherService.getForecastWeather(
                settings.getSolarLatitude(), settings.getSolarLongitude(), 24);

        if (forecastData.isEmpty() || !forecastData.containsKey("hourly")) {
            return new ArrayList<>();
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> hourly = (Map<String, Object>) forecastData.get("hourly");
        @SuppressWarnings("unchecked")
        List<String> times = (List<String>) hourly.get("time");
        @SuppressWarnings("unchecked")
        List<Number> cloudCovers = (List<Number>) hourly.get("cloud_cover");

        List<SolarEnergyReadingDto> result = new ArrayList<>();
        for (int i = 0; i < times.size(); i++) {
            LocalDateTime dt = LocalDateTime.parse(times.get(i));
            int cloud = cloudCovers.get(i).intValue();
            double powerKw = SolarUtils.calculateProduction(settings.getSolarPeakKw(), dt, cloud);

            SolarEnergyReading entity = SolarEnergyReading.builder()
                    .user(user)
                    .timestamp(dt)
                    .powerKw(powerKw)
                    .energyKwh(powerKw)
                    .simulated(true)
                    .build();

            result.add(SolarEnergyMapper.toDto(entity));
        }

        return result;
    }

}
