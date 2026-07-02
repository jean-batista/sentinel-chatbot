package com.jeanbatista.sentinel.dto.request;

import com.jeanbatista.sentinel.domain.validation.LegalAge;
import com.jeanbatista.sentinel.domain.validation.MaxAge;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UserInfoRequestDto(
        @NotBlank(message = "O primeiro nome é obrigatório")
        String firstName,

        @NotBlank(message = "O sobrenome é obrigatório")
        String lastName,

        @NotNull(message = "A data de nascimento é obrigatória")
        @MaxAge(value = 150, message = "A data de nascimento informada é inválida (limite de 150 anos)")
        @Past(message = "A data de nascimento deve estar no passado")
        @LegalAge(message = "O utilizador deve ter pelo menos 18 anos")
        LocalDate birthDate,

        @NotBlank(message = "O nome de utilizador é obrigatório")
        @Size(min = 4, max = 50, message = "O nome de utilizador deve ter entre 4 e 50 caracteres")
        String username,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String password
) {
}
