package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;

public interface AuthControllerDocs {

    @Operation(summary = "Autenticar um usuário", description = "Realiza o login de um usuário com e-mail e senha, retornando um token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login bem-sucedido"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserAuthInfoResponseDto> login(UserCredentialsRequestDto credentials);

    @Operation(summary = "Registrar um novo usuário", description = "Cria uma nova conta de usuário.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos ou e-mail já existente",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> register(UserInfoRequestDto userInfo);

    @Operation(summary = "Atualizar token de acesso",
            description = "Gera um novo token de acesso a partir de um token de atualização válido.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token atualizado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token inválido ou expirado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado (ex: usuário desativado)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    @SecurityRequirement(name = "bearer-key")
    ResponseEntity<UserAuthInfoResponseDto> refreshToken(String token);

}