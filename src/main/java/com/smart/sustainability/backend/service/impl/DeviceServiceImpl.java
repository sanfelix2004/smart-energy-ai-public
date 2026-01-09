package com.smart.sustainability.backend.service.impl;

import com.smart.sustainability.backend.exceptions.*;
import com.smart.sustainability.backend.model.dto.DeviceDto;
import com.smart.sustainability.backend.model.dto.HomeSettingsDto;
import com.smart.sustainability.backend.model.dto.request.CreateDeviceRequest;
import com.smart.sustainability.backend.model.dto.request.UpdateDeviceRequest;
import com.smart.sustainability.backend.model.entity.Device;
import com.smart.sustainability.backend.model.entity.User;
import com.smart.sustainability.backend.model.enums.ApplianceType;
import com.smart.sustainability.backend.repository.DeviceRepository;
import com.smart.sustainability.backend.service.DeviceService;
import com.smart.sustainability.backend.service.HomeSettingsService;
import com.smart.sustainability.backend.service.UserService;
import com.smart.sustainability.backend.scheduler.EnergyHistoryScheduler;
import com.smart.sustainability.backend.utils.Constants;
import com.smart.sustainability.backend.utils.DeviceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
/**
 * Gestisce i dispositivi smart (elettrodomestici).
 * Permette di accenderli, spegnerli e leggere i loro consumi istantanei.
 * Controlla anche che non si superi la potenza massima del contatore.
 */
@Slf4j
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repo;
    private final UserService userService;
    private final HomeSettingsService homeSettingsService;

    private final EnergyHistoryScheduler energyHistoryScheduler;

    private User getCurrentUser() {
        User user = userService.getAuthenticatedUser();
        if (user == null) {
            throw new UnauthorizedException(Constants.UNAUTHORIZED);
        }
        return user;
    }

    private void verifyUniqueness(String code, String name) {
        if (repo.existsByCode(code)) {
            throw new BadRequestException(Constants.DEVICE_CODE_EXISTS);
        }
        if (repo.existsByName(name)) {
            throw new BadRequestException(Constants.DEVICE_NAME_EXISTS);
        }
    }

    @Override
    public DeviceDto create(CreateDeviceRequest request) {

        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException(Constants.DEVICE_NAME_EXISTS);
        }

        String name = request.getName().trim();

        ApplianceType type = (request.getApplianceType() != null)
                ? request.getApplianceType()
                : detectApplianceType(name, request.getCode());

        String code;
        String codeInput = request.getCode();

        if (codeInput != null && !codeInput.isBlank()) {
            code = normalizeCode(codeInput, name);
        } else {
            String typePrefix = (type != null) ? type.name().toLowerCase(Locale.ROOT) : "custom";
            String namePart = name.replaceAll("[^a-zA-Z0-9]+", "_").toLowerCase(Locale.ROOT);
            code = typePrefix + "_" + namePart + "_" + UUID.randomUUID().toString().substring(0, 4);
        }

        verifyUniqueness(code, name);
        User owner = getCurrentUser();

        Device device = DeviceMapper.toEntity(request, owner);
        device.setName(name);
        device.setCode(code);
        device.setApplianceType(type);

        device.assignPowerFromType();
        applyPriorityAndConcurrency(device);
        device.updateCurrentPower();

        repo.save(device);

        // Aggiorno i consumi. Di solito è spento quando lo crei, ma meglio segnarlo per
        // sicurezza.
        energyHistoryScheduler.recordForUser(owner, true);

        return DeviceMapper.toDto(device);
    }

    @Override
    public List<DeviceDto> findAll() {
        User owner = getCurrentUser();
        return repo.findAllByOwnerId(owner.getId())
                .stream()
                .map(DeviceMapper::toDto)
                .toList();
    }

    @Override
    public DeviceDto findById(Long id) {
        User owner = getCurrentUser();
        Device device = repo.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));
        return DeviceMapper.toDto(device);
    }

    @Override
    public DeviceDto findByCode(String code) {
        User owner = getCurrentUser();
        Device device = repo.findByCodeAndOwnerId(code, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));
        return DeviceMapper.toDto(device);
    }

    @Override
    public DeviceDto update(Long id, UpdateDeviceRequest req) {
        User owner = getCurrentUser();
        Device device = repo.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));

        if (req.getName() != null && !req.getName().isBlank()) {
            String newName = req.getName().trim();
            if (!newName.equals(device.getName()) && repo.existsByName(newName)) {
                throw new BadRequestException(Constants.DEVICE_NAME_EXISTS);
            }
            device.setName(newName);
        }

        if (req.getUnit() != null && !req.getUnit().isBlank()) {
            device.setUnit(req.getUnit().trim());
        }

        if (req.getActive() != null) {
            boolean desired = req.getActive();
            if (desired && !device.isActive()) {
                List<String> shedded = ensurePowerLimitNotExceededOnActivation(device, owner);
                device.setActive(true);
                device.setLastSwitchedOn(java.time.LocalDateTime.now());
                DeviceDto dto = DeviceMapper.toDto(device);
                dto.setSheddedDevices(shedded);
                device.updateCurrentPower();
                repo.save(device);

                // Salvo l'evento nel grafico
                energyHistoryScheduler.recordForUser(owner, true);

                return dto;
            } else if (!desired && device.isActive()) {
                device.setActive(false);
            }
        }

        device.updateCurrentPower();
        repo.save(device);

        // Salvo l'evento nel grafico (anche se non è entrato nell'if sopra)
        energyHistoryScheduler.recordForUser(owner, true);

        return DeviceMapper.toDto(device);
    }

    @Override
    public void delete(Long id) {
        User owner = getCurrentUser();
        Device device = repo.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));
        repo.delete(device);

        // Salvo l'evento nel grafico
        energyHistoryScheduler.recordForUser(owner, true);
    }

    @Override
    public DeviceDto activate(Long id) {
        User owner = getCurrentUser();
        Device device = repo.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));

        if (!device.isActive()) {
            List<String> shedded = ensurePowerLimitNotExceededOnActivation(device, owner);
            device.setActive(true);
            device.setLastSwitchedOn(java.time.LocalDateTime.now());
            device.updateCurrentPower();
            repo.save(device);

            // Salvo l'evento nel grafico così si vede subito il picco
            energyHistoryScheduler.recordForUser(owner, true);

            DeviceDto dto = DeviceMapper.toDto(device);
            dto.setSheddedDevices(shedded);
            return dto;
        }
        return DeviceMapper.toDto(device);
    }

    @Override
    public DeviceDto deactivate(Long id) {
        User owner = getCurrentUser();
        Device device = repo.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NotFoundException(Constants.DEVICE_NOT_FOUND));

        if (device.isActive()) {
            device.setActive(false);
            device.updateCurrentPower();
            repo.save(device);

            // Salvo l'evento nel grafico
            energyHistoryScheduler.recordForUser(owner, true);
        }
        return DeviceMapper.toDto(device);
    }

    private List<String> ensurePowerLimitNotExceededOnActivation(Device device, User owner) {

        HomeSettingsDto hs = homeSettingsService.getForCurrentUser();
        double maxKw = hs.getMaxPowerKw();

        if (maxKw <= 0)
            return List.of();

        int maxW = (int) Math.round(maxKw * 1000);

        List<Device> all = repo.findAllByOwnerId(owner.getId());

        List<Device> otherActiveDevices = all.stream()
                .filter(d -> d.isActive() && !d.getId().equals(device.getId()))
                .sorted((d1, d2) -> Integer.compare(d2.getPriority(), d1.getPriority()))
                .toList();

        int currentTotal = otherActiveDevices.stream().mapToInt(Device::getCurrentPowerW).sum();
        int newDeviceLoad = device.getNominalPowerW();
        int projected = currentTotal + newDeviceLoad;

        if (projected <= maxW) {
            return List.of();
        }

        log.info("Overload detected ({}W / {}W). Attempting load shedding...", projected, maxW);

        int deficit = projected - maxW;
        List<String> sheddedNames = new java.util.ArrayList<>();

        for (Device victim : otherActiveDevices) {
            if (deficit <= 0)
                break;

            if (victim.getPriority() < device.getPriority()) {
                log.warn(
                        "Cannot shed device {} (Priority {}) for new device {} (Priority {}). Critical prioritization.",
                        victim.getName(), victim.getPriority(), device.getName(), device.getPriority());
                break;
            }

            log.info("Shedding device: {} (Priority {})", victim.getName(), victim.getPriority());

            victim.setActive(false);
            victim.updateCurrentPower();
            repo.save(victim);
            sheddedNames.add(victim.getName());

            deficit -= (victim.getNominalPowerW() - victim.getStandbyPowerW());
        }

        if (deficit > 0) {
            throw new BadRequestException(Constants.EXCEEDED_MAX_POWER +
                    String.format(" (Previsto: %dW, Max: %dW). Impossibile compensare il carico.", projected, maxW));
        }

        return sheddedNames;
    }

    private String normalizeCode(String code, String name) {
        if (code != null && !code.isBlank()) {
            return code.replaceAll("[^a-zA-Z0-9]+", "_").toLowerCase(Locale.ROOT);
        }
        return name.replaceAll("[^a-zA-Z0-9]+", "_").toLowerCase(Locale.ROOT) + "_" + System.currentTimeMillis();
    }

    private ApplianceType detectApplianceType(String name, String code) {
        String s = (name + " " + (code != null ? code : "")).toLowerCase(Locale.ITALIAN);

        if (s.contains("frigo") || s.contains("fridge"))
            return ApplianceType.FRIDGE;
        if (s.contains("freezer"))
            return ApplianceType.FREEZER;
        if (s.contains("forno"))
            return ApplianceType.OVEN;
        if (s.contains("microonde"))
            return ApplianceType.MICROWAVE;
        if (s.contains("lavastov"))
            return ApplianceType.DISHWASHER;
        if (s.contains("lavatrice"))
            return ApplianceType.WASHING_MACHINE;
        if (s.contains("asciuga"))
            return ApplianceType.DRYER;
        if (s.contains("clima") || s.contains("air"))
            return ApplianceType.AIR_CONDITIONER_MEDIUM;
        if (s.contains("tv"))
            return ApplianceType.TV_LARGE;

        return ApplianceType.CUSTOM;
    }

    private void applyPriorityAndConcurrency(Device device) {
        ApplianceType t = device.getApplianceType();
        device.setConcurrentAllowed(true);
        device.setPriority(Constants.DEFAULT_PRIORITY);

        if (t == null)
            return;

        switch (t) {
            case FRIDGE, FREEZER, ROUTER -> {
                device.setPriority(Constants.PRIORITY_HIGH);
                device.setConcurrentAllowed(true);
            }
            case OVEN, WASHING_MACHINE, DRYER, HEAT_PUMP -> {
                device.setPriority(Constants.PRIORITY_LOW);
                device.setConcurrentAllowed(false);
            }
            default -> {
            }
        }
    }

    @Override
    public int getActivePowerConsumption() {
        User owner = getCurrentUser();
        return repo.findAllByOwnerId(owner.getId()).stream()
                .mapToInt(Device::getCurrentPowerW)
                .sum();
    }
}
