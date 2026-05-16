package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.domain.repositories.SystemConfigRepository;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.services.SystemConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SystemConfigServiceTest {

    @Mock
    private SystemConfigRepository repository;

    @InjectMocks
    private SystemConfigService service;

    private SystemConfig config;

    @BeforeEach
    void setUp() {
        config = new SystemConfig();
        config.setConfigKey(SystemConfigKey.ACTIVE_MODEL);
        config.setConfigValue("llama3.2");
        config.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should get config value successfully")
    void shouldGetConfigValueSuccessfully() {
        when(repository.findByConfigKey(SystemConfigKey.ACTIVE_MODEL)).thenReturn(Optional.of(config));

        String result = service.getConfigValue(SystemConfigKey.ACTIVE_MODEL, "default");

        assertEquals("llama3.2", result);
        verify(repository, times(1)).findByConfigKey(SystemConfigKey.ACTIVE_MODEL);
    }

    @Test
    @DisplayName("Should get default config value when config is not found")
    void shouldGetDefaultConfigValueWhenConfigIsNotFound() {
        when(repository.findByConfigKey(SystemConfigKey.ACTIVE_MODEL)).thenReturn(Optional.empty());

        String result = service.getConfigValue(SystemConfigKey.ACTIVE_MODEL, "default");

        assertEquals("default", result);
        verify(repository, times(1)).findByConfigKey(SystemConfigKey.ACTIVE_MODEL);
    }

    @Test
    @DisplayName("Should get integer config value successfully")
    void shouldGetIntegerConfigValueSuccessfully() {
        SystemConfig intConfig = new SystemConfig();
        intConfig.setConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS);
        intConfig.setConfigValue("24");
        when(repository.findByConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS)).thenReturn(Optional.of(intConfig));

        Integer result = service.getInteger(SystemConfigKey.JWT_EXPIRATION_HOURS, 12);

        assertEquals(24, result);
        verify(repository, times(1)).findByConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS);
    }

    @Test
    @DisplayName("Should get default integer config value when format is invalid")
    void shouldGetDefaultIntegerConfigValueWhenFormatIsInvalid() {
        SystemConfig intConfig = new SystemConfig();
        intConfig.setConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS);
        intConfig.setConfigValue("invalid");
        when(repository.findByConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS)).thenReturn(Optional.of(intConfig));

        Integer result = service.getInteger(SystemConfigKey.JWT_EXPIRATION_HOURS, 12);

        assertEquals(12, result);
        verify(repository, times(1)).findByConfigKey(SystemConfigKey.JWT_EXPIRATION_HOURS);
    }

    @Test
    @DisplayName("Should get boolean config value successfully")
    void shouldGetBooleanConfigValueSuccessfully() {
        SystemConfig boolConfig = new SystemConfig();
        boolConfig.setConfigKey(SystemConfigKey.MAINTENANCE_MODE);
        boolConfig.setConfigValue("true");
        when(repository.findByConfigKey(SystemConfigKey.MAINTENANCE_MODE)).thenReturn(Optional.of(boolConfig));

        Boolean result = service.getBoolean(SystemConfigKey.MAINTENANCE_MODE, false);

        assertTrue(result);
        verify(repository, times(1)).findByConfigKey(SystemConfigKey.MAINTENANCE_MODE);
    }

    @Test
    @DisplayName("Should update config value successfully")
    void shouldUpdateConfigValueSuccessfully() {
        when(repository.findByConfigKey(SystemConfigKey.ACTIVE_MODEL)).thenReturn(Optional.of(config));

        service.updateValue(SystemConfigKey.ACTIVE_MODEL, "phi3");

        assertEquals("phi3", config.getConfigValue());
        verify(repository, times(1)).save(config);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating a non-existent config value")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingANonExistentConfigValue() {
        when(repository.findByConfigKey(SystemConfigKey.ACTIVE_MODEL)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.updateValue(SystemConfigKey.ACTIVE_MODEL, "phi3"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Should find all configs successfully")
    void shouldFindAllConfigsSuccessfully() {
        when(repository.findAll()).thenReturn(List.of(config));

        List<SystemConfig> result = service.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
    }
}