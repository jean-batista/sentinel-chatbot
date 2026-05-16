package com.jeanbatista.sentinel.unittests.mappers;

import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.mappers.UserMapper;
import com.jeanbatista.sentinel.mocks.UserMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserMapperTest {

    private UserMapper mapper;

    @BeforeEach
    void setup() {
        mapper = Mappers.getMapper(UserMapper.class);
    }

    @Test
    @DisplayName(value = "Should map UserInfoRequestDto to User entity")
    void shouldMapUserInfoRequestDtoToUserEntity() {
        // Given
        UserInfoRequestDto dto = UserMocks.mockRequestDto(
                "firstName",
                "lastName",
                "2005-05-12",
                "username",
                "password"
        );

        // Then
        User entity = mapper.toEntity(dto);

        // Assert
        assertNotNull(entity);
        assertEquals(dto.firstName(), entity.getFirstName());
        assertEquals(dto.lastName(), entity.getLastName());
        assertEquals(dto.birthDate(), entity.getBirthDate());
        assertEquals(dto.username(), entity.getUsername());
        assertEquals(dto.password(), entity.getPassword());
    }

    @Test
    @DisplayName(value = "Should map User entity entity to UserAuthInfoResponseDto")
    void shouldMapUserEntityToUserAuthInfoResponseDto() {
        // Given
        User entity = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "2006-08-23",
                null,
                "username",
                "password",
                true,
                false
        );

        // Then
        UserAuthInfoResponseDto dto = mapper.toAuthDto(entity);

        // Assert
        String fullName = entity.getFirstName() + " " + entity.getLastName();
        assertNotNull(dto);
        assertEquals(entity.getId(), dto.id());
        assertEquals(fullName, dto.fullName());
        assertEquals(entity.getUsername(), dto.username());
        assertEquals(entity.getRoles(), dto.roles());
    }

    @Test
    @DisplayName(value = "Should map User entity entity to UserInfoResponseDto")
    void shouldMapUserEntityToUserInfoResponseDto() {
        // Given
        User entity = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "2006-08-23",
                null,
                "username",
                "password",
                true,
                false
        );

        // Then
        UserInfoResponseDto dto = mapper.toInfoDto(entity);

        // Assert
        String fullName = entity.getFirstName() + " " + entity.getLastName();
        assertNotNull(dto);
        assertEquals(entity.getId(), dto.id());
        assertEquals(fullName, dto.fullName());
        assertEquals(entity.getUsername(), dto.username());
        assertEquals(entity.getBirthDate(), dto.birthDate());
        assertEquals(entity.getRoles(), dto.roles());
        assertEquals(entity.getCreatedAt(), dto.createdAt());
        assertEquals(entity.getActive(), dto.active());
    }
}
