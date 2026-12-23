package com.jeanbatista.sentinel.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateConfigRequestDto(
        @NotBlank(message = "O valor da configuração não pode estar vazio")
        String value
) {}