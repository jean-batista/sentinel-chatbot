package com.jeanbatista.sentinel.dto.response;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;

import java.time.LocalDateTime;

public record SystemConfigResponseDto(
        SystemConfigKey configKey,
        String configValue,
        LocalDateTime updatedAt
) {}
