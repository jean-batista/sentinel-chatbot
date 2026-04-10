package com.jeanbatista.sentinel.dto.response;

import java.util.Set;
import java.util.UUID;

public record UserAuthInfoResponseDto(
        UUID id,
        String fullName,
        String username,
        Set<String> roles,
        String token
) {}