package com.jeanbatista.sentinel.mocks;

import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.dto.response.ChatMessageResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChatMocks {

    public static Chat mockEntity(String title, boolean active, User user, List<ChatMessage> messages, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return Chat.builder()
                .id(id)
                .title(title)
                .active(active)
                .user(user)
                .createdAt(now)
                .messages(messages)
                .build();
    }

    public static List<Chat> mockEntityList(Integer quantity, User user, List<ChatMessage> messages, boolean nullId) {
        List<Chat> list = new ArrayList<>();
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        for(int i = 0; i < quantity; i++) {
            list.add(
                    Chat.builder()
                            .id(id)
                            .title("Title " + i)
                            .active(i % 2 == 0)
                            .user(user)
                            .createdAt(now)
                            .messages(messages)
                            .build()
            );
        }
        return list;
    }

    public static ChatResponseDto mockResponseDto(String title, List<ChatMessageResponseDto> messages, boolean nullId) {
        UUID id = nullId ? null : UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return new ChatResponseDto(id, title, now, messages);
    }

}
