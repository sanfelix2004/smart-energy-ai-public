package com.smart.sustainability.backend.service;

import java.util.Map;

public interface WeatherService {
    Map<String, Object> getCurrentWeather(double lat, double lon);

    Map<String, Object> getForecastWeather(double lat, double lon, int days);

    Map<String, Double> getGeocoding(String city, String province, String country);
}
