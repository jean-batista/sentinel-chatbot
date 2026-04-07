package com.jeanbatista.sentinel.domain.dto.response;

import com.jeanbatista.sentinel.domain.enums.MessageRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record ChatMessageResponseDto(
        UUID id,
        String content,
        MessageRole role,
        LocalDateTime createdAt
) {}