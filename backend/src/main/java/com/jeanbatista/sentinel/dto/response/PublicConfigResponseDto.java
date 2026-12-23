package com.jeanbatista.sentinel.dto.response;

public record PublicConfigResponseDto(
        String activeModel,
        String broadcastMessage
) {}