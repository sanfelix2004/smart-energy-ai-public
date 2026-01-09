package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.request.CreateDeviceRequest;
import com.smart.sustainability.backend.model.dto.request.UpdateDeviceRequest;

import java.util.List;

public interface DeviceService {

    DeviceDto create(CreateDeviceRequest request);

    List<DeviceDto> findAll();

    DeviceDto findById(Long id);

    DeviceDto findByCode(String code);

    DeviceDto update(Long id, UpdateDeviceRequest request);

    void delete(Long id);

    DeviceDto activate(Long id);

    DeviceDto deactivate(Long id);

    int getActivePowerConsumption();
}