package com.jeanbatista.sentinel.dto.response;

import java.time.LocalDateTime;

public record HardwareMetricsResponseDto(
        double cpuUsagePercentage,
        int logicalProcessorCount,
        double systemTemperature,
        long totalMemoryBytes,
        long usedMemoryBytes,
        long freeMemoryBytes,
        String osName,
        long systemUptimeSeconds,
        LocalDateTime timestamp,
        GpuMetricsResponseDto gpu
) {}