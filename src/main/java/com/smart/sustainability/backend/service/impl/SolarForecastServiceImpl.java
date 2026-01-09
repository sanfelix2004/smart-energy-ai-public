package com.smart.sustainability.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.sustainability.backend.exceptions.AIProcessingException;
import com.smart.sustainability.backend.exceptions.PhotovoltaicNotEnabledException;
import com.smart.sustainability.backend.exceptions.BadRequestException;
import com.smart.sustainability.backend.exceptions.NotFoundException;
import com.smart.sustainability.backend.model.dto.request.FvCurrentProductionRequestDto;
import com.smart.sustainability.backend.model.dto.request.FvForecastRequestDto;
import com.smart.sustainability.backend.model.dto.response.FvCurrentProductionResponseDto;
import com.smart.sustainability.backend.model.dto.response.FvForecastResponseDto;
import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.repository.HomeSettingsRepository;
import com.smart.sustainability.backend.service.SolarForecastService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.service.WeatherService;
import com.smart.sustainability.backend.utils.AIUtils;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.SolarUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
/**
 * Prevede la produzione solare futura.
 * Incrocia i dati meteo previsti con la capacità dell'impianto per stimare
 * quanta energia avremo a disposizione domani.
 */
@Slf4j
public class SolarForecastServiceImpl implements SolarForecastService {

    private final WeatherService weatherService;
    private final ChatClient chatClient;
    private final UserService userService;
    private final HomeSettingsRepository homeSettingsRepository;
    private final ObjectMapper objectMapper;

    @Override
    public FvCurrentProductionResponseDto getCurrentProduction(FvCurrentProductionRequestDto request) {
        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }

        Map<String, Object> weatherData = weatherService.getCurrentWeather(
                settings.getSolarLatitude(), settings.getSolarLongitude());

        if (weatherData.isEmpty() || !weatherData.containsKey("current")) {
            throw new AIProcessingException("Impossibile recuperare i dati meteo attuali.");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> current = (Map<String, Object>) weatherData.get("current");
        int weatherCode = ((Number) current.get("weather_code")).intValue();
        int cloudCover = ((Number) current.get("cloud_cover")).intValue();
        String condition = SolarUtils.getWeatherCondition(weatherCode);

        LocalDateTime now = LocalDateTime.now();
        double calculatedProduction = SolarUtils.calculateProduction(
                settings.getSolarPeakKw(),
                now,
                cloudCover);

        String prompt = String.format(Constants.AI_SOLAR_CURRENT_PROMPT_TEMPLATE,
                calculatedProduction,
                settings.getSolarPeakKw(),
                condition, cloudCover,
                now.toString(), settings.getSolarLatitude(), settings.getSolarLongitude(),
                calculatedProduction, condition);

        try {
            String response = chatClient.prompt(prompt).call().content();
            String json = AIUtils.extractJson(response);
            FvCurrentProductionResponseDto dto = objectMapper.readValue(json, FvCurrentProductionResponseDto.class);

            dto.setStatus(calculatedProduction > 0.0 ? "PRODUCING" : "ZERO_IRRADIANCE");

            return dto;
        } catch (Exception e) {
            log.error("Error predicting current production: {}", e.getMessage());
            throw new AIProcessingException(Constants.AI_GENERATION_FAILED);
        }
    }

    @Override
    public FvForecastResponseDto getForecast(FvForecastRequestDto request) {
        User user = userService.getAuthenticatedUser();
        HomeSettings settings = homeSettingsRepository.findByUser(user)
                .orElseThrow(() -> new NotFoundException(Constants.HOME_SETTINGS_NOT_FOUND));

        if (!settings.isSolarEnabled()) {
            throw new PhotovoltaicNotEnabledException(Constants.SOLAR_NOT_ENABLED);
        }

        int requestedHours = request.getDays();
        if (requestedHours != 24 && requestedHours != 48 && requestedHours != 72) {
            throw new BadRequestException("Puoi richiedere previsioni solo per 24, 48 o 72 ore.");
        }

        Map<String, Object> forecastData = weatherService.getForecastWeather(
                settings.getSolarLatitude(), settings.getSolarLongitude(), requestedHours);

        if (forecastData.isEmpty() || !forecastData.containsKey("hourly")) {
            throw new AIProcessingException("Impossibile recuperare le previsioni meteo.");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> hourly = (Map<String, Object>) forecastData.get("hourly");
        @SuppressWarnings("unchecked")
        List<String> times = (List<String>) hourly.get("time");
        @SuppressWarnings("unchecked")
        List<Number> cloudCovers = (List<Number>) hourly.get("cloud_cover");

        List<FvForecastResponseDto.DailyForecastDto> dailyForecasts = new ArrayList<>();
        Map<String, FvForecastResponseDto.DailyForecastDto> dailyMap = new LinkedHashMap<>();

        for (int i = 0; i < times.size(); i++) {
            LocalDateTime dt = LocalDateTime.parse(times.get(i));
            String dateLabel = dt.toLocalDate().toString();
            int cloud = cloudCovers.get(i).intValue();

            double prod = SolarUtils.calculateProduction(settings.getSolarPeakKw(), dt, cloud);

            FvForecastResponseDto.DailyForecastDto dayDto = dailyMap.computeIfAbsent(dateLabel, k -> {
                FvForecastResponseDto.DailyForecastDto d = new FvForecastResponseDto.DailyForecastDto();
                d.setDate(k);
                d.setTotalEstimatedKwh(0.0);
                d.setHourlyProduction(new ArrayList<>());
                return d;
            });

            dayDto.setTotalEstimatedKwh(dayDto.getTotalEstimatedKwh() + prod);

            FvForecastResponseDto.HourlyProductionDto hDto = new FvForecastResponseDto.HourlyProductionDto();
            hDto.setHour(dt.getHour());
            hDto.setExpectedKw(prod);
            dayDto.getHourlyProduction().add(hDto);
        }
        dailyForecasts.addAll(dailyMap.values());

        double globalTotal = dailyForecasts.stream()
                .mapToDouble(FvForecastResponseDto.DailyForecastDto::getTotalEstimatedKwh)
                .sum();

        String calculatedJson;
        try {
            calculatedJson = objectMapper.writeValueAsString(dailyForecasts);
        } catch (Exception e) {
            calculatedJson = "Errore serializzazione calcoli";
        }

        String prompt = String.format(Constants.AI_SOLAR_FORECAST_PROMPT_TEMPLATE,
                calculatedJson,
                settings.getSolarPeakKw(),
                settings.getSolarTiltDegrees(), settings.getSolarAzimuthDegrees());

        try {
            String response = chatClient.prompt(prompt).call().content();
            String json = AIUtils.extractJson(response);
            FvForecastResponseDto result = objectMapper.readValue(json, FvForecastResponseDto.class);

            result.setDailyForecasts(dailyForecasts);
            result.setTotalEstimatedProductionKwh(globalTotal);

            result.setStatus(globalTotal > 0.001 ? "OK" : "ZERO_FORECAST");

            return result;
        } catch (Exception e) {
            log.error("Error predicting solar forecast: {}", e.getMessage());
            throw new AIProcessingException(Constants.AI_GENERATION_FAILED);
        }
    }

}
