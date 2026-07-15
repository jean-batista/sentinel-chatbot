package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.controllers.docs.HardwareControllerDocs;
import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.services.HardwareTelemetryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hardware")
@Tag(name = "Hardware", description = "Endpoints para monitoramento de métricas de hardware do sistema")
public class HardwareController implements HardwareControllerDocs {

    @Autowired
    private HardwareTelemetryService hardwareTelemetryService;

    @GetMapping("/metrics")
    @Override
    public ResponseEntity<HardwareMetricsResponseDto> getCurrentMetrics() {
        HardwareMetricsResponseDto metrics = hardwareTelemetryService.getCurrentMetrics();
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/provider")
    @Override
    public ResponseEntity<String> getActiveProvider() {
        String providerName = hardwareTelemetryService.getActiveProviderName();
        return ResponseEntity.ok(providerName);
    }

}