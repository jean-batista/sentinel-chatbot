package com.jeanbatista.sentinel.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record ChatSummaryResponseDto(
        UUID id,
        String title,
        LocalDateTime createdAt
) {}