package com.jeanbatista.sentinel.domain.dto.response;

import java.util.Set;
import java.util.UUID;

public record UserAuthInfoResponseDto(
        UUID id,
        String firstName,
        String lastName,
        String username,
        Set<String> roles,
        String token
) {}