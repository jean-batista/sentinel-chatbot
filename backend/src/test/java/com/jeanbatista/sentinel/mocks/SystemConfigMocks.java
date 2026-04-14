package com.jeanbatista.sentinel.mocks;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.dto.request.SystemConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.SystemConfigResponseDto;

import java.time.LocalDateTime;
import java.util.UUID;

public class SystemConfigMocks {

    public static SystemConfig mockEntity(SystemConfigKey configKey, String configValue, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return SystemConfig.builder()
                .id(id)
                .configKey(configKey)
                .configValue(configValue)
                .updatedAt(now)
                .build();
    }

    public static SystemConfigRequestDto mockRequestDto(SystemConfigKey configKey, String value) {
        return new SystemConfigRequestDto(configKey, value);
    }

    public static SystemConfigResponseDto mockResponseDto(SystemConfigKey configKey, String value) {
        LocalDateTime now = LocalDateTime.now();
        return new SystemConfigResponseDto(configKey, value, now);
    }

}
