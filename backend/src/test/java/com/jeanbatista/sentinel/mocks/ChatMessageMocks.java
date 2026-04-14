package com.jeanbatista.sentinel.mocks;

import com.jeanbatista.sentinel.domain.enums.MessageRole;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.dto.response.ChatMessageResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ChatMessageMocks {

    public static ChatMessage mockEntity(String content, MessageRole role, Chat chat, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return ChatMessage.builder()
                .id(id)
                .content(content)
                .role(role)
                .createdAt(now)
                .chat(chat)
                .build();
    }

    public static ChatMessageResponseDto mockResponseDto(String content, MessageRole role, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return new ChatMessageResponseDto(id, content, role, now);
    }

}
