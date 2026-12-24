package com.jeanbatista.sentinel.providers.hardware;

import com.jeanbatista.sentinel.dto.response.GpuMetricsResponseDto;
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

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;

@Slf4j
@Component
@Order(1)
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
                readNvidiaMetrics()
        );
    }

    @Override
    public boolean supportsCurrentHardware() {
        String osFamily = systemInfo.getOperatingSystem().getFamily().toLowerCase();
        String osName = System.getProperty("os.name", "").toLowerCase();
        boolean isLinux = osFamily.contains("linux") || osName.contains("linux");

        if (!isLinux) {
            return false;
        }

        boolean hasNvidiaGpu = false;
        for (GraphicsCard card : systemInfo.getHardware().getGraphicsCards()) {
            String vendor = card.getVendor().toLowerCase();
            String name = card.getName().toLowerCase();

            if (vendor.contains("nvidia") || name.contains("nvidia") || vendor.contains("10de")) {
                hasNvidiaGpu = true;
                log.info("NVIDIA GPU detected: {}", card.getName());
                break;
            }
        }

        // Fallback: se o OSHI não retornou a GPU, verifica se o nvidia-smi está disponível
        if (!hasNvidiaGpu) {
            hasNvidiaGpu = isNvidiaSmiAvailable();
        }

        if (hasNvidiaGpu) {
            log.info("Supported hardware detected by LinuxNvidiaProvider on OS={} ({})", osFamily, osName);
        }

        return hasNvidiaGpu;
    }

    @Override
    public String getProviderName() {
        return "Linux_NVIDIA_Provider";
    }

    private boolean isNvidiaSmiAvailable() {
        try {
            Process process = new ProcessBuilder("nvidia-smi", "-L").start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private GpuMetricsResponseDto readNvidiaMetrics() {
        try {
            Process process = new ProcessBuilder(
                    "nvidia-smi",
                    "--query-gpu=name,utilization.gpu,temperature.gpu,memory.total,memory.used",
                    "--format=csv,noheader,nounits"
            ).start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                if (process.waitFor() != 0 || line == null || line.isBlank()) {
                    return null;
                }

                String[] parts = line.split(",");
                if (parts.length < 5) {
                    return null;
                }

                String name = parts[0].trim();
                double usage = Double.parseDouble(parts[1].trim());
                double temp = Double.parseDouble(parts[2].trim());
                // nvidia-smi retorna em MiB -> converte para bytes
                long totalBytes = Long.parseLong(parts[3].trim()) * 1024L * 1024L;
                long usedBytes = Long.parseLong(parts[4].trim()) * 1024L * 1024L;

                return new GpuMetricsResponseDto(name, usage, temp, totalBytes, usedBytes);
            }
        } catch (Exception e) {
            log.warn("Failed to read NVIDIA GPU metrics via nvidia-smi: {}", e.getMessage());
            return null;
        }
    }

}
