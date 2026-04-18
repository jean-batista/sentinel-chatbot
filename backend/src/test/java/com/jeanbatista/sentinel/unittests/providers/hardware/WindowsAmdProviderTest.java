package com.jeanbatista.sentinel.unittests.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.WindowsAmdProvider;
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
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.Sensors;
import oshi.software.os.OperatingSystem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WindowsAmdProviderTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SystemInfo systemInfo;

    WindowsAmdProvider provider;

    @BeforeEach
    void setup() {
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        CentralProcessor mockProcessor = mockHal.getProcessor();
        long[] initialTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(initialTicks);
        
        provider = new WindowsAmdProvider(systemInfo);
    }

    @Test
    @DisplayName("Should return true when OS is Windows and CPU is AMD")
    void shouldSupportWindowsAndAmd() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");
        when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("AuthenticAMD");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Windows hardware with AMD CPU");
    }

    @Test
    @DisplayName("Should return false when OS is Linux (even with AMD CPU)")
    void shouldNotSupportLinuxEvenIfAmd() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");
        org.mockito.Mockito.lenient().when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("AuthenticAMD");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support Linux hardware, only Windows");
    }

    @Test
    @DisplayName("Should return false when OS is Windows but CPU is Intel")
    void shouldNotSupportWindowsIfIntelCpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");
        when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("GenuineIntel");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support non-AMD CPUs");
    }

    @Test
    @DisplayName("Should return provider name correctly")
    void shouldReturnProviderName() {
        assertEquals("Windows_AMD_Provider", provider.getProviderName());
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
        
        OperatingSystem.OSVersionInfo mockVersionInfo = new OperatingSystem.OSVersionInfo("10.0.22621", "Windows 11", "22621");

        // Processor mocks
        long[] newTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadBetweenTicks(any(long[].class))).thenReturn(0.3344);
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(newTicks);
        when(mockProcessor.getLogicalProcessorCount()).thenReturn(12);

        // Memory mocks
        when(mockMemory.getTotal()).thenReturn(16000000000L); // ~16GB
        when(mockMemory.getAvailable()).thenReturn(8000000000L); // ~8GB

        // Sensors mock
        when(mockSensors.getCpuTemperature()).thenReturn(48.3);

        // OS mocks
        when(mockOs.getFamily()).thenReturn("Windows");
        when(mockOs.getVersionInfo()).thenReturn(mockVersionInfo);
        when(mockOs.getSystemUptime()).thenReturn(18000L); // 5 hours

        // Act
        HardwareMetricsResponseDto metrics = provider.getMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(33.44, metrics.cpuUsagePercentage(), 0.01);
        assertEquals(12, metrics.logicalProcessorCount());
        assertEquals(48.3, metrics.systemTemperature());
        assertEquals(16000000000L, metrics.totalMemoryBytes());
        assertEquals(8000000000L, metrics.usedMemoryBytes()); // 16 - 8 = 8
        assertEquals(8000000000L, metrics.freeMemoryBytes());
        assertEquals("Windows 10.0.22621", metrics.osName());
        assertEquals(18000L, metrics.systemUptimeSeconds());
        assertNotNull(metrics.timestamp());
    }
}