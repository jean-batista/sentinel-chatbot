package com.jeanbatista.sentinel.integrationtests.domain.repositories;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.domain.repositories.SystemConfigRepository;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.SystemConfigMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test-repository")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class SystemConfigRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    private SystemConfig systemConfig;

    @BeforeEach
    void setup() {
        systemConfigRepository.deleteAll();
        systemConfigRepository.flush();
        systemConfig = SystemConfigMocks.mockEntity(SystemConfigKey.ACTIVE_MODEL, "llama3.2:3b", true);
    }

    @Test
    @DisplayName(value = "Should save SystemConfig entity")
    void shouldSaveSystemConfigEntity() {
        // Then
        SystemConfig savedConfig = systemConfigRepository.save(systemConfig);

        // Assert
        assertNotNull(savedConfig);
        assertNotNull(savedConfig.getId());
        assertEquals(systemConfig.getConfigKey(), savedConfig.getConfigKey());
        assertEquals(systemConfig.getConfigValue(), savedConfig.getConfigValue());
    }

    @Test
    @DisplayName(value = "Should find SystemConfig by ID")
    void shouldFindSystemConfigById() {
        // Given
        SystemConfig savedConfig = systemConfigRepository.save(systemConfig);

        // Then
        SystemConfig findedConfig = systemConfigRepository.findById(savedConfig.getId()).get();

        // Assert
        assertNotNull(findedConfig);
        assertNotNull(findedConfig.getId());
        assertEquals(savedConfig.getConfigKey(), findedConfig.getConfigKey());
        assertEquals(savedConfig.getConfigValue(), findedConfig.getConfigValue());
    }

    @Test
    @DisplayName(value = "Should find all SystemConfigs")
    void shouldFindAllSystemConfigs() {
        // Given
        SystemConfig config1 = SystemConfigMocks.mockEntity(SystemConfigKey.ACTIVE_MODEL, "llama3.2:3b", true);
        SystemConfig config2 = SystemConfigMocks.mockEntity(SystemConfigKey.HARDWARE_PRIORITY, "GPU", true);
        systemConfigRepository.saveAll(Arrays.asList(config1, config2));

        // Then
        List<SystemConfig> configs = systemConfigRepository.findAll();

        // Assert
        assertNotNull(configs);
        assertEquals(2, configs.size());
    }

    @Test
    @DisplayName(value = "Should update a SystemConfig")
    void shouldUpdateASystemConfig() {
        // Given
        SystemConfig savedConfig = systemConfigRepository.save(systemConfig);
        String newValue = "llama3.3:8b";

        // Then
        SystemConfig findedConfig = systemConfigRepository.findById(savedConfig.getId()).get();
        findedConfig.setConfigValue(newValue);
        SystemConfig updatedConfig = systemConfigRepository.save(findedConfig);

        // Assert
        assertNotNull(updatedConfig);
        assertEquals(savedConfig.getId(), updatedConfig.getId());
        assertEquals(newValue, updatedConfig.getConfigValue());

        // Verify persistence
        SystemConfig persistedConfig = systemConfigRepository.findById(savedConfig.getId()).get();
        assertEquals(newValue, persistedConfig.getConfigValue());
    }

    @Test
    @DisplayName(value = "Should delete a SystemConfig")
    void shouldDeleteASystemConfig() {
        // Given
        SystemConfig savedConfig = systemConfigRepository.save(systemConfig);

        // Then
        systemConfigRepository.deleteById(savedConfig.getId());

        // Assert
        Optional<SystemConfig> deletedConfig = systemConfigRepository.findById(savedConfig.getId());
        assertTrue(deletedConfig.isEmpty());
    }

    @Test
    @DisplayName(value = "Should find SystemConfig by Config Key")
    void shouldFindByConfigKey() {
        // Given
        SystemConfig savedConfig = systemConfigRepository.save(systemConfig);

        // Then
        Optional<SystemConfig> findedConfigOpt = systemConfigRepository.findByConfigKey(SystemConfigKey.ACTIVE_MODEL);

        // Assert
        assertTrue(findedConfigOpt.isPresent());
        SystemConfig findedConfig = findedConfigOpt.get();
        assertEquals(savedConfig.getId(), findedConfig.getId());
        assertEquals(SystemConfigKey.ACTIVE_MODEL, findedConfig.getConfigKey());
        assertEquals(savedConfig.getConfigValue(), findedConfig.getConfigValue());
    }
}