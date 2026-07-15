package com.jeanbatista.sentinel.controllers;

import com.jeanbatista.sentinel.controllers.docs.ChatControllerDocs;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatSummaryResponseDto;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.services.ChatService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chats")
@Tag(name = "Chat", description = "Endpoints para gerenciamento de conversas com o chatbot")
public class ChatController implements ChatControllerDocs {

    @Autowired
    private ChatService chatService;

    @PostMapping("/create")
    @Override
    public ResponseEntity<ChatResponseDto> createChat(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody String firstPrompt) {
        ChatResponseDto response = chatService.createChat(userDetails.getId(), firstPrompt);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{chatId}/messages")
    @Override
    public ResponseEntity<ChatResponseDto> processMessage(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody String userPrompt) {
        ChatResponseDto response = chatService.processMessage(chatId, userDetails.getId(), userPrompt);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{chatId}/history")
    @Override
    public ResponseEntity<ChatResponseDto> getChatHistory(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        ChatResponseDto response = chatService.getChatHistory(chatId, userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}")
    @Override
    public ResponseEntity<List<ChatSummaryResponseDto>> findActiveChatsByUserId(@PathVariable UUID userId) {
        List<ChatSummaryResponseDto> list = chatService.findActiveChatsByUserId(userId);
        return ResponseEntity.ok(list);
    }

    @PatchMapping("/{chatId}/title")
    @Override
    public ResponseEntity<Void> updateChatTitle(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody String newTitle) {
        chatService.updateChatTitle(chatId, userDetails.getId(), newTitle);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{chatId}/deactivate")
    @Override
    public ResponseEntity<Void> deactivateChat(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        chatService.deactivateChat(chatId, userDetails.getId());
        return ResponseEntity.noContent().build();
    }
}