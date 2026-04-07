package com.jeanbatista.sentinel.domain.dto.request;

import com.jeanbatista.sentinel.domain.validation.LegalAge;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserCredentialsRequestDto(
        @NotBlank(message = "O primeiro nome não pode ser vazio")
        @Size(max = 100, message = "O primeiro nome deve ter no máximo 100 caracteres")
        String firstName,

        @NotBlank(message = "O sobrenome não pode ser vazio")
        @Size(max = 100, message = "O sobrenome deve ter no máximo 100 caracteres")
        String lastName,

        @NotNull(message = "A data de nascimento é obrigatória")
        @Past(message = "A data de nascimento deve ser no passado")
        @LegalAge(message = "Você deve ter no mínimo 18 anos de idade para se registrar")
        LocalDate birthDate,

        @NotBlank(message = "O nome de usuário não pode ser vazio")
        @Size(min = 4, max = 50, message = "O nome de usuário deve ter entre 4 e 50 caracteres")
        String username,

        @NotBlank(message = "A senha não pode ser vazia")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String password
) {}