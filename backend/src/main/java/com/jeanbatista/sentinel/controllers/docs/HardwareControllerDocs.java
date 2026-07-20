package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.dto.response.HardwareMetricsResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;

public interface HardwareControllerDocs {

    @Operation(summary = "Obter métricas de hardware",
            description = "Retorna as métricas atuais de uso de CPU, memória e disco do sistema. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Métricas retornadas com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<HardwareMetricsResponseDto> getCurrentMetrics();

    @Operation(summary = "Obter provedor de telemetria",
            description = "Informa qual biblioteca está sendo usada para coletar os dados de hardware. Requer ROLE_ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Provedor retornado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<String> getActiveProvider();

}