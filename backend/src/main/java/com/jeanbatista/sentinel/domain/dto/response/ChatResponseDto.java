package com.jeanbatista.sentinel.domain.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ChatResponseDto(
        UUID id,
        String title,
        LocalDateTime createdAt,
        List<ChatMessageResponseDto> messages
) {}