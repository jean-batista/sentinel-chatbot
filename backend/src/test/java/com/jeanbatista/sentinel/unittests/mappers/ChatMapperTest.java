package com.jeanbatista.sentinel.unittests.mappers;

import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatSummaryResponseDto;
import com.jeanbatista.sentinel.mappers.ChatMapper;
import com.jeanbatista.sentinel.mocks.ChatMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ChatMapperTest {

    private ChatMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = Mappers.getMapper(ChatMapper.class);
    }

    @Test
    @DisplayName(value = "Should map Chat entity to ChatResponseDto")
    void shouldMapChatEntityToChatResponseDto() {
        // Given
        Chat entity = ChatMocks.mockEntity("Spring Boot", true, null, new ArrayList<>(), false);

        // Then
        ChatResponseDto dto = mapper.toDto(entity);

        // Assert
        assertNotNull(dto);
        assertEquals(entity.getId(), dto.id());
        assertEquals(entity.getTitle(), dto.title());
        assertEquals(entity.getCreatedAt(), dto.createdAt());
        assertEquals(entity.getMessages().size(), dto.messages().size());
    }

    @Test
    @DisplayName(value = "Should map Chat entity to ChatSummaryResponseDto")
    void shouldMapChatEntityToChatSummaryResponseDto() {
        // Given
        Chat entity = ChatMocks.mockEntity("Spring Boot", true, null, new ArrayList<>(), false);

        // Then
        ChatSummaryResponseDto dto = mapper.toSummaryDto(entity);

        // Assert
        assertNotNull(dto);
        assertEquals(entity.getId(), dto.id());
        assertEquals(entity.getTitle(), dto.title());
        assertEquals(entity.getCreatedAt(), dto.createdAt());
    }

}
