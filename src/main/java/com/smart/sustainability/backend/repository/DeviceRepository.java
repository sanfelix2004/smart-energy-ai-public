package com.smart.sustainability.backend.repository;

import com.smart.sustainability.backend.model.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    boolean existsByCode(String code);

    boolean existsByName(String name);

    List<Device> findAllByOwnerId(Long ownerId);

    List<Device> findByOwner(com.smart.sustainability.backend.model.entity.User owner); // <--- Added this

    Optional<Device> findByIdAndOwnerId(Long id, Long ownerId);

    Optional<Device> findByCodeAndOwnerId(String code, Long ownerId);

    List<Device> findByActiveTrue();
}