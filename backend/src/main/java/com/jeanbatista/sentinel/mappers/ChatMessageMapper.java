package com.jeanbatista.sentinel.mappers;

import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.dto.response.ChatMessageResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {
    ChatMessageResponseDto toDto(ChatMessage chat);
}
