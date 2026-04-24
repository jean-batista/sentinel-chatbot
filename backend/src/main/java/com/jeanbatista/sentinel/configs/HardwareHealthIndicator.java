package com.jeanbatista.sentinel.configs;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Sensors;

@Component
public class HardwareHealthIndicator implements HealthIndicator {

    private final SystemInfo systemInfo;

    public HardwareHealthIndicator(SystemInfo systemInfo) {
        this.systemInfo = systemInfo;
    }

    @Override
    public Health health() {
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        Sensors sensors = hardware.getSensors();
        CentralProcessor processor = hardware.getProcessor();
        GlobalMemory memory = hardware.getMemory();

        double cpuTemp = sensors.getCpuTemperature();

        double cpuLoad = processor.getSystemCpuLoad(200) * 100;

        if (cpuTemp <= 0) {
            return Health.up()
                    .withDetail("cpu_temp", "N/A")
                    .withDetail("status_info", "Sensores não detetados ou sem permissão")
                    .build();
        }

        if (cpuTemp > 85.0) {
            return Health.outOfService()
                    .withDetail("cpu_temp", cpuTemp)
                    .withDetail("cpu_load", String.format("%.2f%%", cpuLoad))
                    .withDetail("alert", "Risco de Thermal Throttling no Processador!")
                    .build();
        }

        return Health.up()
                .withDetail("cpu_temp", String.format("%.1f°C", cpuTemp))
                .withDetail("cpu_load", String.format("%.2f%%", cpuLoad))
                .withDetail("memory_available", String.format("%.2f GB", (double) memory.getAvailable() / (1024 * 1024 * 1024)))
                .withDetail("memory_usage", String.format("%.1f%%", (1.0 - (double) memory.getAvailable() / memory.getTotal()) * 100))
                .withDetail("health_check", "Hardware operando dentro dos limites operacionais de segurança")
                .build();
    }
}