package com.jeanbatista.sentinel.unittests.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.LinuxNvidiaProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Sensors;
import oshi.software.os.OperatingSystem;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LinuxNvidiaProviderTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SystemInfo systemInfo;

    LinuxNvidiaProvider provider;

    @BeforeEach
    void setup() {
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        CentralProcessor mockProcessor = mockHal.getProcessor();
        long[] initialTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(initialTicks);
        
        provider = new LinuxNvidiaProvider(systemInfo);
    }

    @Test
    @DisplayName("Should return true when OS is Linux and has an NVIDIA GPU by Vendor")
    void shouldSupportLinuxAndNvidiaByVendor() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");

        // Given
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("NVIDIA Corporation");
        when(mockGpu.getName()).thenReturn("GeForce RTX 3060");

        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Then
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Linux hardware with NVIDIA GPU");
    }

    @Test
    @DisplayName("Should return true when OS is Linux and has an NVIDIA GPU by Name")
    void shouldSupportLinuxAndNvidiaByName() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");

        // Given
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("Unknown");
        when(mockGpu.getName()).thenReturn("NVIDIA GeForce RTX 3060");

        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Then
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Linux hardware with NVIDIA GPU by Name");
    }

    @Test
    @DisplayName("Should return false when OS is Windows (even with NVIDIA GPU)")
    void shouldNotSupportWindowsEvenIfNvidia() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");

        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        org.mockito.Mockito.lenient().when(mockGpu.getVendor()).thenReturn("NVIDIA");
        org.mockito.Mockito.lenient().when(mockGpu.getName()).thenReturn("GeForce RTX 4090");
        org.mockito.Mockito.lenient().when(mockHal.getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Then
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support Windows hardware, only Linux");
    }

    @Test
    @DisplayName("Should return false when OS is Linux but GPU is from AMD/Intel")
    void shouldNotSupportLinuxIfAmdGpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");

        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("Advanced Micro Devices, Inc.");
        when(mockGpu.getName()).thenReturn("AMD Radeon RX 6700 XT");
        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Then
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support non-NVIDIA GPUs");
    }

    @Test
    @DisplayName("Should return false when OS is Linux but there is no dedicated GPU")
    void shouldNotSupportLinuxIfNoGpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");
        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(Collections.emptyList());

        // Then
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support if the machine has no graphics cards");
    }

    @Test
    @DisplayName("Should return provider name correctly")
    void shouldReturnProviderName() {
        assertEquals("Linux_NVIDIA_Provider", provider.getProviderName());
    }

    @Test
    @DisplayName("Should return hardware metrics successfully")
    void shouldGetMetricsSuccessfully() {
        // Given
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        OperatingSystem mockOs = systemInfo.getOperatingSystem();

        CentralProcessor mockProcessor = mockHal.getProcessor();
        GlobalMemory mockMemory = mockHal.getMemory();
        Sensors mockSensors = mockHal.getSensors();
        
        OperatingSystem.OSVersionInfo mockVersionInfo = new OperatingSystem.OSVersionInfo(
                "5.15.0-105-generic",
                "Ubuntu",
                "1"
        );

        // Processor mocks
        long[] newTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadBetweenTicks(any(long[].class))).thenReturn(0.4567);
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(newTicks);
        when(mockProcessor.getLogicalProcessorCount()).thenReturn(16);

        // Memory mocks
        when(mockMemory.getTotal()).thenReturn(32000000000L); // ~32GB
        when(mockMemory.getAvailable()).thenReturn(12000000000L); // ~12GB

        // Sensors mock
        when(mockSensors.getCpuTemperature()).thenReturn(45.5);

        // OS mocks
        when(mockOs.getFamily()).thenReturn("Linux");
        when(mockOs.getVersionInfo()).thenReturn(mockVersionInfo);
        when(mockOs.getSystemUptime()).thenReturn(3600L); // 1 hour

        // Then
        HardwareMetricsResponseDto metrics = provider.getMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(45.67, metrics.cpuUsagePercentage(), 0.01);
        assertEquals(16, metrics.logicalProcessorCount());
        assertEquals(45.5, metrics.systemTemperature());
        assertEquals(32000000000L, metrics.totalMemoryBytes());
        assertEquals(20000000000L, metrics.usedMemoryBytes()); // 32 - 12 = 20
        assertEquals(12000000000L, metrics.freeMemoryBytes());
        assertEquals("Linux 5.15.0-105-generic", metrics.osName());
        assertEquals(3600L, metrics.systemUptimeSeconds());
        assertNotNull(metrics.timestamp());
    }
}