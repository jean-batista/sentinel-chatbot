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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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