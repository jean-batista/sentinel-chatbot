package com.jeanbatista.sentinel.domain.dto.response;

public record HardwareMetricsResponseDto(
        double cpuUsagePercentage,
        double memoryUsagePercentage,
        double gpuUsagePercentage,
        String activeModel,
        String ollamaStatus
) {}