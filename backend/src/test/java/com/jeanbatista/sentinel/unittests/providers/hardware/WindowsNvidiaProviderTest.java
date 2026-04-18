package com.jeanbatista.sentinel.unittests.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.WindowsNvidiaProvider;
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
class WindowsNvidiaProviderTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SystemInfo systemInfo;

    WindowsNvidiaProvider provider;

    @BeforeEach
    void setup() {
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        CentralProcessor mockProcessor = mockHal.getProcessor();
        long[] initialTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(initialTicks);
        
        provider = new WindowsNvidiaProvider(systemInfo);
    }

    @Test
    @DisplayName("Should return true when OS is Windows and has an NVIDIA GPU by Vendor")
    void shouldSupportWindowsAndNvidiaByVendor() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");

        // Given
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("NVIDIA Corporation");
        when(mockGpu.getName()).thenReturn("GeForce RTX 4070 Ti");

        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Windows hardware with NVIDIA GPU");
    }

    @Test
    @DisplayName("Should return true when OS is Windows and has an NVIDIA GPU by Name")
    void shouldSupportWindowsAndNvidiaByName() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");

        // Given
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("Unknown");
        when(mockGpu.getName()).thenReturn("NVIDIA GeForce GTX 1660");

        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Windows hardware with NVIDIA GPU by Name");
    }

    @Test
    @DisplayName("Should return false when OS is Linux (even with NVIDIA GPU)")
    void shouldNotSupportLinuxEvenIfNvidia() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");

        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        GraphicsCard mockGpu = mock(GraphicsCard.class);
        org.mockito.Mockito.lenient().when(mockGpu.getVendor()).thenReturn("NVIDIA");
        org.mockito.Mockito.lenient().when(mockGpu.getName()).thenReturn("GeForce RTX 3090");
        org.mockito.Mockito.lenient().when(mockHal.getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support Linux hardware, only Windows");
    }

    @Test
    @DisplayName("Should return false when OS is Windows but GPU is from AMD/Intel")
    void shouldNotSupportWindowsIfAmdGpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");

        GraphicsCard mockGpu = mock(GraphicsCard.class);
        when(mockGpu.getVendor()).thenReturn("Advanced Micro Devices, Inc.");
        when(mockGpu.getName()).thenReturn("AMD Radeon RX 7900 XTX");
        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(List.of(mockGpu));

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support non-NVIDIA GPUs");
    }

    @Test
    @DisplayName("Should return false when OS is Windows but there is no dedicated GPU")
    void shouldNotSupportWindowsIfNoGpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");
        when(systemInfo.getHardware().getGraphicsCards()).thenReturn(Collections.emptyList());

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support if the machine has no graphics cards");
    }

    @Test
    @DisplayName("Should return provider name correctly")
    void shouldReturnProviderName() {
        assertEquals("Windows_NVIDIA_Provider", provider.getProviderName());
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
        
        OperatingSystem.OSVersionInfo mockVersionInfo = new OperatingSystem.OSVersionInfo("10.0.19045", "Windows 10", "19045");

        // Processor mocks
        long[] newTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadBetweenTicks(any(long[].class))).thenReturn(0.6789);
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(newTicks);
        when(mockProcessor.getLogicalProcessorCount()).thenReturn(20);

        // Memory mocks
        when(mockMemory.getTotal()).thenReturn(64000000000L); // ~64GB
        when(mockMemory.getAvailable()).thenReturn(40000000000L); // ~40GB

        // Sensors mock
        when(mockSensors.getCpuTemperature()).thenReturn(42.8);

        // OS mocks
        when(mockOs.getFamily()).thenReturn("Windows");
        when(mockOs.getVersionInfo()).thenReturn(mockVersionInfo);
        when(mockOs.getSystemUptime()).thenReturn(86400L); // 24 hours

        // Act
        HardwareMetricsResponseDto metrics = provider.getMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(67.89, metrics.cpuUsagePercentage(), 0.01);
        assertEquals(20, metrics.logicalProcessorCount());
        assertEquals(42.8, metrics.systemTemperature());
        assertEquals(64000000000L, metrics.totalMemoryBytes());
        assertEquals(24000000000L, metrics.usedMemoryBytes()); // 64 - 40 = 24
        assertEquals(40000000000L, metrics.freeMemoryBytes());
        assertEquals("Windows 10.0.19045", metrics.osName());
        assertEquals(86400L, metrics.systemUptimeSeconds());
        assertNotNull(metrics.timestamp());
    }
}