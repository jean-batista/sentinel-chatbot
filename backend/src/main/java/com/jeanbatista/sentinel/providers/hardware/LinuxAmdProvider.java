package com.jeanbatista.sentinel.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Sensors;
import oshi.software.os.OperatingSystem;

import java.time.LocalDateTime;

@Slf4j
@Component
@Order(1)
public class LinuxAmdProvider implements HardwareProvider {

    private final SystemInfo systemInfo;
    private long[] previousCpuTicks;

    public LinuxAmdProvider(SystemInfo systemInfo) {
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

        log.debug("Gathering metrics using Linux_AMD provider. CPU: {}%, Used RAM: {} bytes",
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

        boolean isLinux = os.getFamily().toLowerCase().contains("linux");

        String vendor = hal.getProcessor().getProcessorIdentifier().getVendor().toLowerCase();
        boolean isAmd = vendor.contains("amd");

        boolean supported = isLinux && isAmd;

        if (supported) {
            log.info("Supported hardware detected by LinuxAmdProvider: OS={}, CPU Vendor={}", os.getFamily(), vendor);
        }

        return supported;
    }

    @Override
    public String getProviderName() {
        return "Linux_AMD_Provider";
    }
}
