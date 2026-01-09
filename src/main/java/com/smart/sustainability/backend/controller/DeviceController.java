package com.smart.sustainability.backend.controller;

import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.request.CreateDeviceRequest;
import com.smart.sustainability.backend.model.dto.request.UpdateDeviceRequest;
import com.smart.sustainability.backend.utils.Constants;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // <--- Import aggiunto

@RequestMapping(Constants.DEVICE_BASE_PATH)
public interface DeviceController {

    @PostMapping
    DeviceDto create(@RequestBody CreateDeviceRequest request);

    @GetMapping
    List<DeviceDto> getAll();

    @GetMapping(Constants.DEVICE_ID_PATH)
    DeviceDto getById(@PathVariable Long id);

    @GetMapping(Constants.DEVICE_CODE_PATH)
    DeviceDto getByCode(@PathVariable String code);

    @GetMapping("/types")
    List<Map<String, Object>> getDeviceTypes();

    @PatchMapping(Constants.DEVICE_ID_PATH)
    DeviceDto update(
            @PathVariable Long id,
            @RequestBody UpdateDeviceRequest request
    );

    @DeleteMapping(Constants.DEVICE_ID_PATH)
    void delete(@PathVariable Long id);

    @PatchMapping(Constants.DEVICE_ACTIVATE_PATH)
    DeviceDto activate(@PathVariable Long id);

    @PatchMapping(Constants.DEVICE_DEACTIVATE_PATH)
    DeviceDto deactivate(@PathVariable Long id);

    @GetMapping("/active-power")
    int getActivePowerConsumption();
}