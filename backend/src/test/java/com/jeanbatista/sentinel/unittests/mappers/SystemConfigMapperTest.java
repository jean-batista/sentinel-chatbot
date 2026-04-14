package com.jeanbatista.sentinel.unittests.mappers;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.dto.request.SystemConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.SystemConfigResponseDto;
import com.jeanbatista.sentinel.mappers.SystemConfigMapper;
import com.jeanbatista.sentinel.mocks.SystemConfigMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class SystemConfigMapperTest {

    private SystemConfigMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(SystemConfigMapper.class);
    }

    @Test
    @DisplayName(value = "Should map SystemConfig entity to SystemConfigResponseDto")
    void shouldMapSystemConfigEntityToSystemConfigResponseDto() {
        // Given
        SystemConfig entity = SystemConfigMocks.mockEntity(SystemConfigKey.ACTIVE_MODEL, "value", false);

        // Then
        SystemConfigResponseDto dto = mapper.toDto(entity);

        // Assert
        assertEquals(entity.getConfigKey(), dto.configKey());
        assertEquals(entity.getConfigValue(), dto.configValue());
        assertEquals(entity.getUpdatedAt(), dto.updatedAt());
    }

    @Test
    @DisplayName(value = "Should map SystemConfigRequestDto to SystemConfig entity")
    void shouldMapSystemConfigRequestDtoToSystemConfigEntity() {
        // Given
        SystemConfigRequestDto dto = SystemConfigMocks.mockRequestDto(SystemConfigKey.ACTIVE_MODEL, "value");

        // Then
        SystemConfig entity = mapper.toEntity(dto);

        // Assert
        assertNull(entity.getId());
        assertEquals(dto.key(), entity.getConfigKey());
        assertEquals(dto.value(), entity.getConfigValue());
        assertNull(entity.getUpdatedAt());
    }

}
