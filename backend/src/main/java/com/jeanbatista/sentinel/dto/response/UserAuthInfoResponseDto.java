package com.jeanbatista.sentinel.dto.response;

import com.jeanbatista.sentinel.domain.enums.UserRole;

import java.util.Set;
import java.util.UUID;

public record UserAuthInfoResponseDto(
        UUID id,
        String fullName,
        String username,
        Set<UserRole> roles,
        String token
) {}