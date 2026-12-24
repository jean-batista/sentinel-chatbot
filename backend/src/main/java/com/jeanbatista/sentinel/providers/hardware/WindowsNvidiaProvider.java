package com.jeanbatista.sentinel.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Sensors;
import oshi.software.os.OperatingSystem;

import java.time.LocalDateTime;


@Slf4j
@Component
@Order(1)
public class WindowsNvidiaProvider implements HardwareProvider {

    private final SystemInfo systemInfo;
    private long[] previousCpuTicks;

    public WindowsNvidiaProvider(SystemInfo systemInfo) {
        this.systemInfo = systemInfo;
        this.previousCpuTicks = systemInfo.getHardware().getProcessor().getSystemCpuLoadTicks();
    }

    @Override
    public HardwareMetricsResponseDto getMetrics() {
        HardwareAbstractionLayer hal = systemInfo.getHardware();
        OperatingSystem os = systemInfo.getOperatingSystem();

        CentralProcessor processor = hal.getProcessor();
        GlobalMemory memory = hal.getMemory();
        Sensors sensors = hal.getSensors();

        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(previousCpuTicks) * 100;
        previousCpuTicks = processor.getSystemCpuLoadTicks();

        int logicalCores = processor.getLogicalProcessorCount();

        double temperature = sensors.getCpuTemperature();

        long totalRam = memory.getTotal();
        long freeRam = memory.getAvailable();
        long usedRam = totalRam - freeRam;

        String osName = os.getFamily() + " " + os.getVersionInfo().getVersion();
        long uptime = os.getSystemUptime();

        log.debug("Gathering metrics using Windows_NVIDIA provider. CPU: {}%, Used RAM: {} bytes",
                String.format("%.2f", cpuLoad), usedRam);

        return new HardwareMetricsResponseDto(
                Math.round(cpuLoad * 100.0) / 100.0,
                logicalCores,
                temperature,
                totalRam,
                usedRam,
                freeRam,
                osName,
                uptime,
                LocalDateTime.now(),
                null
        );
    }

    @Override
    public boolean supportsCurrentHardware() {
        OperatingSystem os = systemInfo.getOperatingSystem();
        HardwareAbstractionLayer hal = systemInfo.getHardware();

        boolean isWindows = os.getFamily().toLowerCase().contains("windows");

        boolean hasNvidiaGpu = false;
        for (GraphicsCard card : hal.getGraphicsCards()) {
            String vendor = card.getVendor().toLowerCase();
            String name = card.getName().toLowerCase();

            if (vendor.contains("nvidia") || name.contains("nvidia")) {
                hasNvidiaGpu = true;
                log.info("NVIDIA GPU detected on Windows: {}", card.getName());
                break;
            }
        }

        boolean supported = isWindows && hasNvidiaGpu;

        if (supported) {
            log.info("Supported hardware detected by WindowsNvidiaProvider on OS={}", os.getFamily());
        }

        return supported;
    }

    @Override
    public String getProviderName() {
        return "Windows_NVIDIA_Provider";
    }
}
