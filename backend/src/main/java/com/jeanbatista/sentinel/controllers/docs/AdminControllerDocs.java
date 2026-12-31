package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface AdminControllerDocs {

    @Operation(summary = "Listar todos os usuários",
            description = "Retorna uma lista paginada de todos os usuários. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuários retornada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Page<UserInfoResponseDto>> findAllUsers(
            @Parameter(description = "Filtrar por status de usuário (ativo/inativo)") Boolean active,
            Pageable pageable);

    @Operation(summary = "Buscar usuário por ID",
            description = "Retorna os detalhes de um usuário específico pelo seu ID. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> findUserById(@Parameter(description = "ID do usuário") UUID id);

    @Operation(summary = "Buscar usuário por e-mail", description = "Retorna os detalhes de um usuário específico pelo seu e-mail. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> findUserByUsername(@Parameter(description = "E-mail do usuário") String username);

    @Operation(summary = "Promover um usuário",
            description = "Promove o nível de acesso de um usuário (USER -> ADMIN, ADMIN -> SUPER_ADMIN). Requer ROLE_SUPER_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário promovido com sucesso",
                    content = @Content(schema = @Schema(implementation = UserInfoResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Regra de negócio violada (ex: usuário já é SUPER_ADMIN)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "422",
                    description = "Não é possível processar a requisição (ex: promover usuário inativo)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> promote(@Parameter(description = "ID do usuário a ser promovido") UUID id);

    @Operation(summary = "Rebaixar um usuário",
            description = "Rebaixa o nível de acesso de um usuário (SUPER_ADMIN -> ADMIN, ADMIN -> USER). Requer ROLE_SUPER_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário rebaixado com sucesso",
                    content = @Content(schema = @Schema(implementation = UserInfoResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Regra de negócio violada (ex: último SUPER_ADMIN)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "422",
                    description = "Não é possível processar a requisição (ex: rebaixar usuário inativo)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<UserInfoResponseDto> demote(@Parameter(description = "ID do usuário a ser rebaixado") UUID id);

    @Operation(summary = "Desativar um usuário", description = "Desativa a conta de um usuário. Requer ROLE_SUPER_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário desativado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "422",
                    description = "Não é possível processar a requisição (ex: usuário já inativo)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> deactivate(@Parameter(description = "ID do usuário a ser desativado") UUID id);

    @Operation(summary = "Reativar um usuário", description = "Reativa a conta de um usuário. Requer ROLE_SUPER_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário reativado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "422",
                    description = "Não é possível processar a requisição (ex: usuário já ativo)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> reactivate(@Parameter(description = "ID do usuário a ser reativado") UUID id);

}