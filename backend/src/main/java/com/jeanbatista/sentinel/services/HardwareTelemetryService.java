package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.HardwareProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HardwareTelemetryService {

    @Autowired
    private List<HardwareProvider> providers;

    public HardwareMetricsResponseDto getCurrentMetrics() {
        HardwareProvider activeProvider = providers.stream()
                .filter(HardwareProvider::supportsCurrentHardware)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No hardware provider available."));

        return activeProvider.getMetrics();
    }

    public String getActiveProviderName() {
        return providers.stream()
                .filter(HardwareProvider::supportsCurrentHardware)
                .map(HardwareProvider::getProviderName)
                .findFirst()
                .orElse("None");
    }

}
