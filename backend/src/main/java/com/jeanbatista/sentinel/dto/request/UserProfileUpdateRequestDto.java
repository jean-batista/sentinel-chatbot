package com.jeanbatista.sentinel.dto.request;

import com.jeanbatista.sentinel.domain.validation.LegalAge;
import com.jeanbatista.sentinel.domain.validation.MaxAge;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record UserProfileUpdateRequestDto(
        @NotBlank(message = "O primeiro nome é obrigatório")
        String firstName,

        @NotBlank(message = "O sobrenome é obrigatório")
        String lastName,

        @NotNull(message = "A data de nascimento é obrigatória")
        @MaxAge(value = 150, message = "A data de nascimento informada é inválida (limite de 150 anos)")
        @Past(message = "A data de nascimento deve estar no passado")
        @LegalAge(message = "O utilizador deve ter pelo menos 18 anos")
        LocalDate birthDate
) {}
