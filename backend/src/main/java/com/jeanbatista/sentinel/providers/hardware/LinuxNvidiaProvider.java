package com.jeanbatista.sentinel.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import lombok.extern.slf4j.Slf4j;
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
public class LinuxNvidiaProvider implements HardwareProvider {

    private final SystemInfo systemInfo;
    private long[] previousCpuTicks;

    public LinuxNvidiaProvider(SystemInfo systemInfo) {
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

        log.debug("Gathering metrics using Linux_NVIDIA provider. CPU: {}%, Used RAM: {} bytes",
                String.format("%.2f", cpuLoad), usedRam);

        // TODO (Future): When adding GPU metrics to DTO, you can integrate nvidia-smi command reading here.

        return new HardwareMetricsResponseDto(
                Math.round(cpuLoad * 100.0) / 100.0,
                logicalCores,
                temperature,
                totalRam,
                usedRam,
                freeRam,
                osName,
                uptime,
                LocalDateTime.now()
        );
    }

    @Override
    public boolean supportsCurrentHardware() {
        OperatingSystem os = systemInfo.getOperatingSystem();
        HardwareAbstractionLayer hal = systemInfo.getHardware();

        boolean isLinux = os.getFamily().toLowerCase().contains("linux");

        boolean hasNvidiaGpu = false;
        for (GraphicsCard card : hal.getGraphicsCards()) {
            String vendor = card.getVendor().toLowerCase();
            String name = card.getName().toLowerCase();

            if (vendor.contains("nvidia") || name.contains("nvidia")) {
                hasNvidiaGpu = true;
                log.info("NVIDIA GPU detected: {}", card.getName());
                break;
            }
        }

        boolean supported = isLinux && hasNvidiaGpu;

        if (supported) {
            log.info("Supported hardware detected by LinuxNvidiaProvider on OS={}", os.getFamily());
        }

        return supported;
    }

    @Override
    public String getProviderName() {
        return "Linux_NVIDIA_Provider";
    }
}
