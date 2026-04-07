package com.jeanbatista.sentinel.domain.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessageRequestDto(
        @NotBlank(message = "O prompt não pode ser vazio")
        @Size(max = 5000, message = "O prompt excedeu o limite máximo de caracteres permitido")
        String prompt
) {}