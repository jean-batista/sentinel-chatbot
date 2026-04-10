package com.jeanbatista.sentinel.mappers;

import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.dto.request.SystemConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.SystemConfigResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SystemConfigMapper {

    @Mapping(source = "key", target = "configKey")
    @Mapping(source = "value", target = "configValue")
    SystemConfig toEntity(SystemConfigRequestDto dto);
    SystemConfigResponseDto toDto(SystemConfig entity);
}
