package com.smart.sustainability.backend.controller.impl;

import com.smart.sustainability.backend.controller.DeviceController;
import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.request.CreateDeviceRequest;
import com.smart.sustainability.backend.model.dto.request.UpdateDeviceRequest;
import com.smart.sustainability.backend.model.enums.ApplianceType;
import com.smart.sustainability.backend.service.DeviceService;
import com.smart.sustainability.backend.utils.Constants;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
/**
 * Controller per i dispositivi.
 * Riceve le richieste dal frontend per creare nuovi dispositivi, accenderli
 * o leggere quanto stanno consumando in questo momento.
 */
@Slf4j
@RequestMapping(Constants.DEVICE_BASE_PATH)
public class DeviceControllerImpl implements DeviceController {

    private final DeviceService service;

    @Override
    @PostMapping
    public DeviceDto create(@RequestBody CreateDeviceRequest request) {
        return service.create(request);
    }

    @Override
    @GetMapping
    public List<DeviceDto> getAll() {
        return service.findAll();
    }

    @Override
    @GetMapping(Constants.DEVICE_ID_PATH)
    public DeviceDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Override
    @GetMapping(Constants.DEVICE_CODE_PATH)
    public DeviceDto getByCode(@PathVariable String code) {
        return service.findByCode(code);
    }

    @Override
    @GetMapping(Constants.DEVICE_TYPES_PATH)
    public List<Map<String, Object>> getDeviceTypes() {
        return Arrays.stream(ApplianceType.values())
                .map(type -> Map.of(
                        "key", type.name(),
                        "label", type.getDisplayName(),
                        "power", (Object) type.getNominalPowerW()))
                .collect(Collectors.toList());
    }

    @Override
    @PatchMapping(Constants.DEVICE_ID_PATH)
    public DeviceDto update(@PathVariable Long id, @RequestBody UpdateDeviceRequest request) {
        return service.update(id, request);
    }

    @Override
    @DeleteMapping(Constants.DEVICE_ID_PATH)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @Override
    @PatchMapping(Constants.DEVICE_ACTIVATE_PATH)
    public DeviceDto activate(@PathVariable Long id) {
        return service.activate(id);
    }

    @Override
    @PatchMapping(Constants.DEVICE_DEACTIVATE_PATH)
    public DeviceDto deactivate(@PathVariable Long id) {
        return service.deactivate(id);
    }

    @Override
    @GetMapping(Constants.DEVICE_ACTIVE_POWER_PATH)
    public int getActivePowerConsumption() {
        return service.getActivePowerConsumption();
    }
}
