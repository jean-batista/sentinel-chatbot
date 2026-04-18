package com.jeanbatista.sentinel.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;

public interface HardwareProvider {
    HardwareMetricsResponseDto getMetrics();
    boolean supportsCurrentHardware();
    String getProviderName();
}
