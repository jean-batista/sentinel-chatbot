package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.providers.hardware.HardwareProvider;
import com.jeanbatista.sentinel.services.HardwareTelemetryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HardwareTelemetryServiceTest {

    @Mock
    private HardwareProvider provider1;

    @Mock
    private HardwareProvider provider2;

    @InjectMocks
    private HardwareTelemetryService service;

    private HardwareMetricsResponseDto metricsDto;

    @BeforeEach
    void setUp() {
        metricsDto = new HardwareMetricsResponseDto(
                50.0,
                8,
                45.5,
                16000000000L,
                8000000000L,
                8000000000L,
                "Linux",
                3600L,
                LocalDateTime.now()
        );
        ReflectionTestUtils.setField(service, "providers", List.of(provider1, provider2));
    }

    @Test
    @DisplayName("Should return current metrics successfully from supported provider")
    void shouldReturnCurrentMetricsSuccessfullyFromSupportedProvider() {
        when(provider1.supportsCurrentHardware()).thenReturn(false);
        when(provider2.supportsCurrentHardware()).thenReturn(true);
        when(provider2.getMetrics()).thenReturn(metricsDto);

        HardwareMetricsResponseDto result = service.getCurrentMetrics();

        assertNotNull(result);
        assertEquals(8, result.logicalProcessorCount());
        assertEquals("Linux", result.osName());
        verify(provider1, times(1)).supportsCurrentHardware();
        verify(provider2, times(1)).supportsCurrentHardware();
        verify(provider2, times(1)).getMetrics();
    }

    @Test
    @DisplayName("Should throw IllegalStateException when no hardware provider supports current hardware")
    void shouldThrowIllegalStateExceptionWhenNoHardwareProviderSupportsCurrentHardware() {
        when(provider1.supportsCurrentHardware()).thenReturn(false);
        when(provider2.supportsCurrentHardware()).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.getCurrentMetrics());
    }

    @Test
    @DisplayName("Should return active provider name successfully")
    void shouldReturnActiveProviderNameSuccessfully() {
        when(provider1.supportsCurrentHardware()).thenReturn(false);
        when(provider2.supportsCurrentHardware()).thenReturn(true);
        when(provider2.getProviderName()).thenReturn("Provider2Name");

        String result = service.getActiveProviderName();

        assertEquals("Provider2Name", result);
    }

    @Test
    @DisplayName("Should return 'None' when no provider is active")
    void shouldReturnNoneWhenNoProviderIsActive() {
        when(provider1.supportsCurrentHardware()).thenReturn(false);
        when(provider2.supportsCurrentHardware()).thenReturn(false);

        String result = service.getActiveProviderName();

        assertEquals("None", result);
    }
}