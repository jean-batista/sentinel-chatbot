package com.jeanbatista.sentinel.unittests.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.LinuxAmdProvider;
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
class LinuxAmdProviderTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SystemInfo systemInfo;

    LinuxAmdProvider provider;

    @BeforeEach
    void setup() {
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        CentralProcessor mockProcessor = mockHal.getProcessor();
        long[] initialTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(initialTicks);
        
        provider = new LinuxAmdProvider(systemInfo);
    }

    @Test
    @DisplayName("Should return true when OS is Linux and CPU is AMD")
    void shouldSupportLinuxAndAmd() {
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");
        when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("AuthenticAMD");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Should support Linux hardware with AMD CPU");
    }

    @Test
    @DisplayName("Should return false when OS is Windows (even with AMD CPU)")
    void shouldNotSupportWindowsEvenIfAmd() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Windows");
        org.mockito.Mockito.lenient().when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("AuthenticAMD");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support Windows hardware, only Linux");
    }

    @Test
    @DisplayName("Should return false when OS is Linux but CPU is Intel")
    void shouldNotSupportLinuxIfIntelCpu() {
        // Given
        when(systemInfo.getOperatingSystem().getFamily()).thenReturn("Linux");
        when(systemInfo.getHardware().getProcessor().getProcessorIdentifier().getVendor()).thenReturn("GenuineIntel");

        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertFalse(result, "Should not support non-AMD CPUs");
    }

    @Test
    @DisplayName("Should return provider name correctly")
    void shouldReturnProviderName() {
        assertEquals("Linux_AMD_Provider", provider.getProviderName());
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
        
        OperatingSystem.OSVersionInfo mockVersionInfo = new OperatingSystem.OSVersionInfo("6.1.0-21-amd64", "Debian", "1");

        // Processor mocks
        long[] newTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadBetweenTicks(any(long[].class))).thenReturn(0.8521);
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(newTicks);
        when(mockProcessor.getLogicalProcessorCount()).thenReturn(24);

        // Memory mocks
        when(mockMemory.getTotal()).thenReturn(64000000000L); // ~64GB
        when(mockMemory.getAvailable()).thenReturn(30000000000L); // ~30GB

        // Sensors mock
        when(mockSensors.getCpuTemperature()).thenReturn(60.1);

        // OS mocks
        when(mockOs.getFamily()).thenReturn("Linux");
        when(mockOs.getVersionInfo()).thenReturn(mockVersionInfo);
        when(mockOs.getSystemUptime()).thenReturn(14400L); // 4 hours

        // Act
        HardwareMetricsResponseDto metrics = provider.getMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(85.21, metrics.cpuUsagePercentage(), 0.01);
        assertEquals(24, metrics.logicalProcessorCount());
        assertEquals(60.1, metrics.systemTemperature());
        assertEquals(64000000000L, metrics.totalMemoryBytes());
        assertEquals(34000000000L, metrics.usedMemoryBytes()); // 64 - 30 = 34
        assertEquals(30000000000L, metrics.freeMemoryBytes());
        assertEquals("Linux 6.1.0-21-amd64", metrics.osName());
        assertEquals(14400L, metrics.systemUptimeSeconds());
        assertNotNull(metrics.timestamp());
    }
}