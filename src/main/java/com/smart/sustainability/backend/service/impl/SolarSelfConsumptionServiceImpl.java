package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.SolarSelfConsumptionException;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.model.dto.SolarEnergyReadingDto;
import com.smart.sustainability.backend.model.dto.SolarSelfConsumptionDto;
import com.smart.sustainability.backend.service.EnergyStatusService;
import com.smart.sustainability.backend.service.SolarSimulationService;
import com.smart.sustainability.backend.service.SolarSelfConsumptionService;
import com.smart.sustainability.backend.utils.Constants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
/**
 * Calcola l'autoconsumo.
 * Ci dice quanta dell'energia prodotta dai pannelli siamo riusciti a usare
 * subito
 * (gratis) e quanta invece abbiamo dovuto prelevare dalla rete (a pagamento).
 */
public class SolarSelfConsumptionServiceImpl implements SolarSelfConsumptionService {

        private final SolarSimulationService solarSimulationService;
        private final EnergyStatusService energyStatusService;

        @Override
        public SolarSelfConsumptionDto calculateCurrentSelfConsumption() {

                SolarEnergyReadingDto solar = solarSimulationService.simulateCurrentProduction();
                if (solar == null) {
                        throw new SolarSelfConsumptionException(Constants.SOLAR_SELF_CONSUMPTION_NOT_AVAILABLE);
                }
                double p_pv = solar.getPowerKw();

                HomeEnergyStatusDto home = energyStatusService.getCurrentStatusForUser();
                if (home == null) {
                        throw new SolarSelfConsumptionException(Constants.SOLAR_CONSUMPTION_NOT_AVAILABLE);
                }
                double p_load = home.getTotalConsumptionW() / 1000.0;

                double p_batt = 0.0;
                double p_batt_discharge = Math.max(0, p_batt);
                double p_batt_charge = Math.max(0, -p_batt);

                double availablePower = p_pv + p_batt_discharge;
                double p_self = Math.min(p_load, availablePower);

                double p_import = Math.max(0, p_load - availablePower);

                double surplus = Math.max(0, availablePower - p_load);
                double p_export = Math.max(0, surplus - p_batt_charge);

                double selfConsumptionPerc = p_pv > 0 ? (p_self / p_pv) * 100.0 : 0.0;
                double solarCoveragePerc = p_load > 0 ? (p_self / p_load) * 100.0 : 0.0;

                return SolarSelfConsumptionDto.builder()
                                .productionKw(round(p_pv))
                                .consumptionKw(round(p_load))
                                .selfConsumptionKw(round(p_self))
                                .gridImportKw(round(p_import))
                                .gridExportKw(round(p_export))
                                .selfConsumptionPercentage(round(selfConsumptionPerc))
                                .solarCoveragePercentage(round(solarCoveragePerc))
                                .build();
        }

        private double round(double v) {
                return Math.round(v * 100.0) / 100.0;
        }
}
