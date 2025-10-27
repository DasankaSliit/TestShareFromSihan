package com.medistore.medistore.repository;

import com.medistore.medistore.model.Settings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SettingsRepository extends JpaRepository<Settings, Long> {
    Optional<Settings> findTopByOrderByIdAsc();
}
