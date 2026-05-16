package com.jeanbatista.sentinel.dto.response;

import com.jeanbatista.sentinel.domain.enums.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UserInfoResponseDto(
        UUID id,
        String fullName,
        String username,
        LocalDate birthDate,
        Set<UserRole> roles,
        LocalDateTime createdAt,
        Boolean active
) {}
