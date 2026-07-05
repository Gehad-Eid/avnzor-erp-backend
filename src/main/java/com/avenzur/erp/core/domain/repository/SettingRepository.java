package com.avenzur.erp.core.domain.repository;

import com.avenzur.erp.core.domain.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SettingRepository extends JpaRepository<Setting, UUID> {

    Optional<Setting> findByKey(String key);

    List<Setting> findByCategory(String category);
}
