package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.AIConsumptionController;
import com.smart.sustainability.backend.model.dto.SolarAggregateDto;
import com.smart.sustainability.backend.service.AIConsumptionService;
import com.smart.sustainability.backend.service.ConsumptionAggregationService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.smart.sustainability.backend.model.dto.response.ConsumptionForecastResponseDto;

/**
 * Controller per l'IA dei consumi.
 * Espone gli endpoint per chiedere all'intelligenza artificiale consigli su
 * come
 * risparmiare energia in base ai dati raccolti.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(Constants.AI_BASE_PATH + Constants.CONSUMPTION_BASE_PATH)
public class AIConsumptionControllerImpl implements AIConsumptionController {

    private final AIConsumptionService aiService;
    private final ConsumptionAggregationService consumptionService;

    @Override
    @GetMapping(Constants.PATH_ANALYZE)
    public ResponseEntity<Map<String, String>> analyze(@RequestParam(Constants.PARAM_PERIOD) String period) {

        SolarAggregateDto data;

        switch (period.toLowerCase()) {
            case Constants.PERIOD_DAY:
                data = consumptionService.aggregateDaily();
                break;
            case Constants.PERIOD_MONTH:
                data = consumptionService.aggregateMonthly();
                break;
            case Constants.PERIOD_YEAR:
                data = consumptionService.aggregateYearly();
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(Map.of(Constants.KEY_ERROR, Constants.INVALID_PERIOD_MSG));
        }

        try {
            String analysis = aiService.analyzeConsumptionTrend(data, period);
            return ResponseEntity.ok(Map.of(Constants.KEY_ANALYSIS, analysis));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(Map.of(Constants.KEY_ANALYSIS,
                    "Errore del server durante l'analisi: " + e.getMessage()));
        }
    }

    @Override
    @GetMapping(Constants.PATH_FORECAST)
    public ResponseEntity<ConsumptionForecastResponseDto> getForecast() {
        return ResponseEntity.ok(aiService.getConsumptionForecast());
    }
}
