package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.services.HardwareTelemetryService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hardware")
public class HardwareController {

    @Autowired
    private HardwareTelemetryService hardwareTelemetryService;

    @GetMapping("/metrics")
    public ResponseEntity<HardwareMetricsResponseDto> getCurrentMetrics() {
        HardwareMetricsResponseDto metrics = hardwareTelemetryService.getCurrentMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/provider")
    public ResponseEntity<String> getActiveProvider() {
        String providerName = hardwareTelemetryService.getActiveProviderName();
        return ResponseEntity.ok(providerName);
    }

}