package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import com.jeanbatista.sentinel.security.details.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;

public interface UserControllerDocs {

    @Operation(summary = "Buscar meu perfil", description = "Retorna os detalhes do perfil do usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil do usuário retornado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> getMyProfile(CustomUserDetails userDetails);

    @Operation(summary = "Atualizar meu perfil", description = "Atualiza as informações de perfil (nome, sobrenome, data de nascimento) do usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Perfil atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> updateProfile(
            CustomUserDetails userDetails,
            UserProfileUpdateRequestDto userProfileUpdateRequestDto
    );

    @Operation(summary = "Atualizar minha senha", description = "Atualiza a senha do usuário autenticado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Senha atualizada com sucesso"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados de entrada inválidos ou regra de negócio violada (ex: senha nova igual à antiga)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> updatePassword(
            CustomUserDetails userDetails,
            UserPasswordUpdateRequestDto userPasswordUpdateRequestDto
    );

    @Operation(summary = "Atualizar meu e-mail (username)", description = "Atualiza o e-mail de login do usuário autenticado. Retorna um novo token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "E-mail atualizado com sucesso, novo token retornado"),
            @ApiResponse(responseCode = "400",
                    description = "Dados de entrada inválidos ou regra de negócio violada (ex: e-mail novo igual ao antigo)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserAuthInfoResponseDto> updateUsername(
            CustomUserDetails userDetails,
            UserUsernameUpdateRequestDto userUsernameUpdateRequestDto
    );

}