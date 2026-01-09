package com.smart.sustainability.backend.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

import com.smart.sustainability.backend.model.dto.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponseDto> buildResponse(HttpStatus status, String message) {
        ErrorResponseDto error = ErrorResponseDto.builder()
                .status(status.value())
                .message(message)
                .timestamp(LocalDateTime.now().toString())
                .build();
        return new ResponseEntity<>(error, status);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponseDto> handleBadRequest(BadRequestException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorResponseDto> handleUnauthorized(UnauthorizedException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(NotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(PowerLimitExceededException.class)
    public ResponseEntity<ErrorResponseDto> handlePowerLimit(PowerLimitExceededException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ConcurrentDevicesLimitException.class)
    public ResponseEntity<ErrorResponseDto> handleConcurrentLimit(ConcurrentDevicesLimitException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ApplianceConflictException.class)
    public ResponseEntity<ErrorResponseDto> handleApplianceConflict(ApplianceConflictException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(AIProcessingException.class)
    public ResponseEntity<ErrorResponseDto> handleAIProcessing(AIProcessingException ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(EnergyStatusException.class)
    public ResponseEntity<ErrorResponseDto> handleEnergyStatus(EnergyStatusException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(SolarEnergyException.class)
    public ResponseEntity<ErrorResponseDto> handleSolarEnergyException(SolarEnergyException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(SolarAggregationException.class)
    public ResponseEntity<ErrorResponseDto> handleSolarAggregation(SolarAggregationException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(SolarSelfConsumptionException.class)
    public ResponseEntity<ErrorResponseDto> handleSolarSelfConsumption(SolarSelfConsumptionException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PhotovoltaicNotEnabledException.class)
    public ResponseEntity<ErrorResponseDto> handlePhotovoltaicNotEnabled(PhotovoltaicNotEnabledException ex) {
        // 403 Forbidden: Feature is disabled for this user/home
        return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage());
    }
}
