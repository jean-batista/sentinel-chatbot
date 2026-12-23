package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.dto.request.UpdateConfigRequestDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface SystemConfigControllerDocs {

    @Operation(summary = "Listar todas as configurações do sistema",
            description = "Retorna uma lista de todas as configurações chave-valor do sistema. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de configurações retornada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<List<SystemConfig>> getAllConfigs();

    @Operation(summary = "Obter valor de uma configuração",
            description = "Retorna o valor de uma configuração específica do sistema. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Valor da configuração retornado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chave de configuração não encontrada",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<String> getConfigValue(@Parameter(description = "Chave da configuração") SystemConfigKey key);

    @Operation(summary = "Atualizar valor de uma configuração",
            description = "Atualiza o valor de uma configuração do sistema. Requer ROLE_SUPER_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Valor atualizado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chave de configuração não encontrada",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> updateConfigValue(
            @Parameter(description = "Chave da configuração a ser atualizada") SystemConfigKey key,
            @Parameter(description = "Novo valor para a configuração") UpdateConfigRequestDto newValue);

}