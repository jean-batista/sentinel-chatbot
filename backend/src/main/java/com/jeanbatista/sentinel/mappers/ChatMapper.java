package com.jeanbatista.sentinel.mappers;

import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    ChatResponseDto toDto(Chat entity);
}
