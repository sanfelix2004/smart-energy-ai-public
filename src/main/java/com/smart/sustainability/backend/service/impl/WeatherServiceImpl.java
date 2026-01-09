package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.service.WeatherService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
/**
 * Servizio Meteo (Simulato).
 * In un'app reale chiamerebbe un'API esterna, qui simula le condizioni meteo
 * (soleggiato, nuvoloso) per influenzare la produzione dei pannelli.
 */
public class WeatherServiceImpl implements WeatherService {

    private final RestTemplate restTemplate;

    @Override
    public Map<String, Object> getCurrentWeather(double lat, double lon) {
        try {
            String url = UriComponentsBuilder.fromUriString(Constants.OPEN_METEO_BASE_URL)
                    .queryParam("latitude", lat)
                    .queryParam("longitude", lon)
                    .queryParam("current", "weather_code,cloud_cover,is_day")
                    .queryParam("timezone", "auto")
                    .toUriString();

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return response != null ? response : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching current weather: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<String, Object> getForecastWeather(double lat, double lon, int days) {
        try {
            int forecastDays = (days / 24) + 1;

            String url = UriComponentsBuilder.fromUriString(Constants.OPEN_METEO_BASE_URL)
                    .queryParam("latitude", lat)
                    .queryParam("longitude", lon)
                    .queryParam("hourly", "weather_code,cloud_cover,temperature_2m")
                    .queryParam("forecast_days", forecastDays)
                    .queryParam("timezone", "auto")
                    .toUriString();

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            return response != null ? response : Collections.emptyMap();
        } catch (Exception e) {
            log.error("Error fetching forecast weather: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Map<String, Double> getGeocoding(String city, String province, String country) {
        try {
            String url = UriComponentsBuilder.fromUriString("https://geocoding-api.open-meteo.com/v1/search")
                    .queryParam("name", city)
                    .queryParam("count", 10)
                    .queryParam("language", "it")
                    .queryParam("format", "json")
                    .toUriString();

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("results")) {
                return Collections.emptyMap();
            }

            @SuppressWarnings("unchecked")
            java.util.List<Map<String, Object>> results = (java.util.List<Map<String, Object>>) response.get("results");

            if (results == null || results.isEmpty()) {
                return Collections.emptyMap();
            }

            Map<String, Object> bestMatch = null;
            if (country != null && !country.isBlank()) {
                for (Map<String, Object> res : results) {
                    String resCountry = (String) res.get("country");
                    if (resCountry != null && resCountry.equalsIgnoreCase(country)) {
                        bestMatch = res;
                        break;
                    }
                }
            }

            if (bestMatch == null) {
                bestMatch = results.get(0);
            }

            Double lat = ((Number) bestMatch.get("latitude")).doubleValue();
            Double lon = ((Number) bestMatch.get("longitude")).doubleValue();

            return Map.of("lat", lat, "lon", lon);

        } catch (Exception e) {
            log.error("Error performing geocoding: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }
}
