package com.jeanbatista.sentinel.unittests.mappers;

import com.jeanbatista.sentinel.domain.enums.MessageRole;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.dto.response.ChatMessageResponseDto;
import com.jeanbatista.sentinel.mappers.ChatMessageMapper;
import com.jeanbatista.sentinel.mocks.ChatMessageMocks;
import com.jeanbatista.sentinel.mocks.ChatMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ChatMessageMapperTest {

    private ChatMessageMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(ChatMessageMapper.class);
    }

    @Test
    @DisplayName(value = "Should map ChatMessage entity to ChatMessageResponseDto")
    void shouldMapChatMessageEntityToChatMessageResponseDto() {

        // Given
        ChatMessage entity = ChatMessageMocks.mockEntity("content", MessageRole.USER, null, false);

        // Then
        ChatMessageResponseDto dto = mapper.toDto(entity);

        // Assert
        assertEquals(entity.getId(), dto.id());
        assertEquals(entity.getContent(), dto.content());
        assertEquals(entity.getRole(), dto.role());
        assertEquals(entity.getCreatedAt(), dto.createdAt());
    }

}
