package com.smart.sustainability.backend.repository;

import com.smart.sustainability.backend.model.entity.HomeSettings;
import com.smart.sustainability.backend.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HomeSettingsRepository extends JpaRepository<HomeSettings, Long> {
    Optional<HomeSettings> findByUser(User user);
}
