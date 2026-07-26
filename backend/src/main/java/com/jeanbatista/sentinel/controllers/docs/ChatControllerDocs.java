package com.jeanbatista.sentinel.controllers.docs;

import com.jeanbatista.sentinel.dto.request.ChatMessageRequestDto;
import com.jeanbatista.sentinel.dto.request.UpdateChatTitleRequestDto;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatSummaryResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import com.jeanbatista.sentinel.security.details.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

public interface ChatControllerDocs {

    @Operation(summary = "Criar um novo chat", description = "Inicia uma nova conversa com um prompt inicial.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Chat criado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<ChatResponseDto> createChat(CustomUserDetails userDetails, ChatMessageRequestDto firstPrompt);

    @Operation(summary = "Enviar uma mensagem", description = "Continua uma conversa existente enviando um novo prompt.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mensagem processada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado (ex: usuário não é dono do chat)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chat não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<ChatResponseDto> processMessage(
            UUID chatId,
            CustomUserDetails userDetails,
            ChatMessageRequestDto userPrompt
    );

    @Operation(summary = "Obter histórico do chat", description = "Retorna todo o histórico de mensagens de um chat específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Histórico retornado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado (ex: usuário não é dono do chat)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chat não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<ChatResponseDto> getChatHistory(UUID chatId, CustomUserDetails userDetails);

    @Operation(summary = "Listar chats do usuário", description = "Retorna uma lista de resumos de todos os chats ativos de um usuário.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de chats retornada com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<List<ChatSummaryResponseDto>> findActiveChatsByUserId(UUID userId);

    @Operation(summary = "Atualizar título do chat", description = "Altera o título de um chat específico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Título atualizado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado (ex: usuário não é dono do chat)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chat não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> updateChatTitle(
            UUID chatId,
            CustomUserDetails userDetails,
            UpdateChatTitleRequestDto updateChatTitleRequestDto
    );

    @Operation(summary = "Desativar um chat", description = "Marca um chat como inativo (não o exclui).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Chat desativado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado (ex: usuário não é dono do chat)",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
            @ApiResponse(responseCode = "404", description = "Chat não encontrado",
                    content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
    })
    ResponseEntity<Void> deactivateChat(UUID chatId, CustomUserDetails userDetails);

}