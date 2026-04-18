package com.jeanbatista.sentinel.unittests.providers.hardware;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.GenericCpuProvider;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenericCpuProviderTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private SystemInfo systemInfo;

    GenericCpuProvider provider;

    @BeforeEach
    void setup() {
        HardwareAbstractionLayer mockHal = systemInfo.getHardware();
        CentralProcessor mockProcessor = mockHal.getProcessor();
        long[] initialTicks = new long[CentralProcessor.TickType.values().length];
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(initialTicks);
        
        provider = new GenericCpuProvider(systemInfo);
    }

    @Test
    @DisplayName("Should always return true for supportsCurrentHardware")
    void shouldAlwaysSupportCurrentHardware() {
        // Act
        boolean result = provider.supportsCurrentHardware();

        // Assert
        assertTrue(result, "Generic CPU Provider should always be supported as fallback");
    }

    @Test
    @DisplayName("Should return provider name correctly")
    void shouldReturnProviderName() {
        assertEquals("Generic_CPU_Provider", provider.getProviderName());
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
        when(mockProcessor.getSystemCpuLoadBetweenTicks(any(long[].class))).thenReturn(0.5678);
        when(mockProcessor.getSystemCpuLoadTicks()).thenReturn(newTicks);
        when(mockProcessor.getLogicalProcessorCount()).thenReturn(8);

        // Memory mocks
        when(mockMemory.getTotal()).thenReturn(16000000000L); // ~16GB
        when(mockMemory.getAvailable()).thenReturn(4000000000L); // ~4GB

        // Sensors mock
        when(mockSensors.getCpuTemperature()).thenReturn(55.2);

        // OS mocks
        when(mockOs.getFamily()).thenReturn("Windows");
        when(mockOs.getVersionInfo()).thenReturn(mockVersionInfo);
        when(mockOs.getSystemUptime()).thenReturn(7200L); // 2 hours

        // Act
        HardwareMetricsResponseDto metrics = provider.getMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(56.78, metrics.cpuUsagePercentage(), 0.01);
        assertEquals(8, metrics.logicalProcessorCount());
        assertEquals(55.2, metrics.systemTemperature());
        assertEquals(16000000000L, metrics.totalMemoryBytes());
        assertEquals(12000000000L, metrics.usedMemoryBytes()); // 16 - 4 = 12
        assertEquals(4000000000L, metrics.freeMemoryBytes());
        assertEquals("Windows 10.0.19045", metrics.osName());
        assertEquals(7200L, metrics.systemUptimeSeconds());
        assertNotNull(metrics.timestamp());
    }
}