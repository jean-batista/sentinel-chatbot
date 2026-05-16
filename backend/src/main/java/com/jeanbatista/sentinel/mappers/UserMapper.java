package com.jeanbatista.sentinel.mappers;

import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(UserInfoRequestDto userInfoRequestDto);

    @Mapping(target = "fullName", expression = "java(entity.getFirstName() + \" \" + entity.getLastName())")
    UserAuthInfoResponseDto toAuthDto(User entity);

    @Mapping(target = "fullName", expression = "java(entity.getFirstName() + \" \" + entity.getLastName())")
    UserInfoResponseDto toInfoDto(User entity);

}
