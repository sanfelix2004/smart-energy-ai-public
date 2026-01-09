package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.HomeEnergyStatusDto;
import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.service.DeviceService;
import com.smart.sustainability.backend.service.EnergyStatusService;
import com.smart.sustainability.backend.service.HomeSettingsService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
/**
 * Monitora lo stato energetico generale della casa.
 * Ci dice quanta energia stiamo producendo col fotovoltaico, quanta ne
 * consumiamo,
 * e quanta ne stiamo prelevando o immettendo nella rete elettrica.
 */
public class EnergyStatusServiceImpl implements EnergyStatusService {

        private final DeviceService deviceService;
        private final HomeSettingsService homeSettingsService;

        @Override
        public HomeEnergyStatusDto getCurrentStatusForUser() {

                HomeSettingsDto settings = homeSettingsService.getForCurrentUser();
                double maxKw = settings.getMaxPowerKw();
                int maxW = (int) Math.round(maxKw * 1000);

                List<DeviceDto> allDevices = deviceService.findAll();

                List<DeviceDto> activeDevices = allDevices.stream()
                                .filter(DeviceDto::isActive)
                                .toList();

                int totalW = activeDevices.stream()
                                .mapToInt(DeviceDto::getCurrentPowerW)
                                .sum();

                int remaining = maxW - totalW;

                boolean nearLimit = (remaining <= com.smart.sustainability.backend.utils.Constants.NEAR_LIMIT_THRESHOLD_W
                                && remaining > 0);
                boolean overLimit = remaining < 0;

                return HomeEnergyStatusDto.builder()
                                .totalConsumptionW(totalW)
                                .maxPowerKw(maxKw)
                                .remainingMarginW(remaining)
                                .nearLimit(nearLimit)
                                .overLimit(overLimit)
                                .activeDevices(activeDevices)
                                .allDevices(allDevices)
                                .settings(settings)
                                .build();
        }
}
