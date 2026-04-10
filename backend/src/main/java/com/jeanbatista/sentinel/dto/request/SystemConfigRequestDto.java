package com.jeanbatista.sentinel.dto.request;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SystemConfigRequestDto(
        @NotNull(message = "A chave da configuração é obrigatória")
        SystemConfigKey key,

        @NotBlank(message = "O valor da configuração não pode ser vazio")
        @Size(max = 255, message = "O valor excede o tamanho máximo")
        String value
) {}
