package com.jeanbatista.sentinel.dto.response;

public record GpuMetricsResponseDto(
        String name,
        double usagePercentage,
        double temperatureCelsius,
        long totalMemoryBytes,
        long usedMemoryBytes
) {}