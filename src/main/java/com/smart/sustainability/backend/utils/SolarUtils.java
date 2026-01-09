package com.smart.sustainability.backend.utils;

import java.time.LocalDateTime;

public class SolarUtils {

    public static double calculateProduction(double peakKw, int hour, int month, int cloudCover) {
        if (hour < 0 || hour > 23) {
            return 0.0;
        }

        double hourlyCoeff = Constants.HOURLY_SOLAR_COEFFICIENTS[hour];
        double seasonalFactor = Constants.MONTHLY_SEASONAL_FACTORS[month - 1];

        double cloudFactor = 1.0 - (cloudCover / 100.0);

        double production = peakKw * hourlyCoeff * seasonalFactor * cloudFactor;

        return Math.max(0.0, production);
    }

    public static double calculateProduction(double peakKw, LocalDateTime dt, int cloudCover) {
        return calculateProduction(peakKw, dt.getHour(), dt.getMonthValue(), cloudCover);
    }

    public static String getWeatherCondition(int code) {
        if (code == 0)
            return Constants.WEATHER_CLEAR_SKY;
        if (code <= 3)
            return Constants.WEATHER_PARTLY_CLOUDY;
        if (code <= 48)
            return Constants.WEATHER_FOG;
        if (code <= 55)
            return Constants.WEATHER_DRIZZLE;
        if (code <= 65)
            return Constants.WEATHER_RAIN;
        if (code <= 75)
            return Constants.WEATHER_SNOW;
        if (code <= 82)
            return Constants.WEATHER_RAIN_SHOWERS;
        if (code <= 86)
            return Constants.WEATHER_SNOW_SHOWERS;
        if (code <= 99)
            return Constants.WEATHER_THUNDERSTORM;
        return Constants.WEATHER_UNKNOWN + " (" + code + ")";
    }
}
