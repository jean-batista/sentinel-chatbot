package com.jeanbatista.sentinel.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateChatTitleRequestDto (
        @NotBlank(message = "O título do chat não pode estar vazio")
        String title
) {}
