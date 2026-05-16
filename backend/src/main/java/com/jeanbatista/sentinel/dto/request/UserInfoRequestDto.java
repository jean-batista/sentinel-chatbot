package com.jeanbatista.sentinel.dto.request;

import com.jeanbatista.sentinel.domain.validation.LegalAge;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserInfoRequestDto(
        @NotBlank(message = "O primeiro nome é obrigatório")
        String firstName,

        @NotBlank(message = "O último nome é obrigatório")
        String lastName,

        @NotNull(message = "A data de nascimento é obrigatória")
        @LegalAge(message = "O utilizador deve ter pelo menos 18 anos")
        LocalDate birthDate,

        @NotBlank(message = "O nome de utilizador é obrigatório")
        @Size(min = 4, max = 50)
        String username,

        @NotBlank(message = "A palavra-passe é obrigatória")
        @Size(min = 8, message = "A palavra-passe deve ter no mínimo 8 caracteres")
        String password
) {
}
