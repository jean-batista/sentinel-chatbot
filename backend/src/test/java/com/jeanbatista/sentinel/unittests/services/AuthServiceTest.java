package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import com.jeanbatista.sentinel.services.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService service;

    private User entity;
    private UserAuthInfoResponseDto userAuthInfoResponseDto;

    @BeforeEach
    void setup() {
        entity = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "2006-08-23",
                null,
                "username",
                "password",
                true,
                false
        );
    }

    @Test
    @DisplayName("Should login a user with valid credentials successfully")
    void shouldLoginAnUserWithYourCredentialsWithSuccess() {
        // Given
        Authentication auth = mock(Authentication.class);
        CustomUserDetails userDetails = new CustomUserDetails(entity);
        userAuthInfoResponseDto = UserMocks.mockResponseDto(entity.getFirstName(), entity.getLastName(), false);
        UserCredentialsRequestDto userCredentialsRequestDto = UserMocks.mockRequestDto("username", "password");

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(auth);
        when(auth.getPrincipal()).thenReturn(userDetails);
        when(jwtTokenProvider.createToken(any(), any(), any(), any())).thenReturn(userAuthInfoResponseDto);

        // Then
        UserAuthInfoResponseDto response = service.login(userCredentialsRequestDto);

        // Assert
        assertNotNull(response);
        assertEquals(userAuthInfoResponseDto.id(), response.id());
        assertEquals(userAuthInfoResponseDto.fullName(), response.fullName());
        assertEquals(userAuthInfoResponseDto.username(), response.username());
        assertEquals(userAuthInfoResponseDto.roles(), response.roles());
        assertEquals(userAuthInfoResponseDto.token(), response.token());
    }

    @Test
    @DisplayName("Should refresh an existing token successfully")
    void shouldRefreshTokenWithSuccess() {
        // Given
        String username = "username";
        String token = UserMocks.generateRandomToken(username);
        userAuthInfoResponseDto = UserMocks.mockResponseDto(entity.getFirstName(), entity.getLastName(), false);
        Authentication auth = mock(Authentication.class);

        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getAuthentication(token)).thenReturn(auth);
        when(auth.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(entity));
        when(jwtTokenProvider.createToken(any(), any(), any(), any())).thenReturn(userAuthInfoResponseDto);

        // Then
        UserAuthInfoResponseDto response = service.refreshToken(token);

        // Assert
        assertNotNull(response);
        assertEquals(userAuthInfoResponseDto.id(), response.id());
        assertEquals(userAuthInfoResponseDto.fullName(), response.fullName());
        assertEquals(userAuthInfoResponseDto.username(), response.username());
        assertEquals(userAuthInfoResponseDto.roles(), response.roles());
        assertEquals(userAuthInfoResponseDto.token(), response.token());
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when trying to refresh with a null token")
    void shouldThrowAnInvalidTokenExceptionWhenTokenIsNull() {
        // Given
        String token = UserMocks.generateRandomToken(null);

        // Then & Assert
        Exception exception = assertThrows(InvalidTokenException.class, () -> service.refreshToken(token));
        assertEquals("Invalid token", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when trying to refresh an invalid token")
    void shouldThrowAnInvalidTokenExceptionWhenTokenIsInvalid() {
        // Given
        String token = "invalid token";

        // Then & Assert
        Exception exception = assertThrows(InvalidTokenException.class, () -> service.refreshToken(token));
        assertEquals("Invalid token", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when refreshing token for a non-existent user")
    void shouldThrownAnResourceNotFoundExceptionWhenUserNotFound() {
        // Given
        String token = UserMocks.generateRandomToken("username");
        Authentication auth = mock(Authentication.class);
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getAuthentication(token)).thenReturn(auth);
        when(auth.getName()).thenReturn("username");
        when(userRepository.findByUsername(any(String.class))).thenReturn(Optional.empty());


        // Then & Assert
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> service.refreshToken(token));
        assertEquals("User not found", exception.getMessage());
    }

    @Test
    @DisplayName("Should return true when validating a valid token")
    void shouldReturnTrueWhenTokenIsValid() {
        // Given
        String token = UserMocks.generateRandomToken("username");
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);

        // Then
        boolean isValid = service.validateCurrentToken(token);

        // Assert
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Should return false when validating an invalid token")
    void shouldReturnFalseWhenTokenIsValid() {
        // Given
        String token = UserMocks.generateRandomToken("username");
        when(jwtTokenProvider.validateToken(token)).thenReturn(false);

        // Then
        boolean isValid = service.validateCurrentToken(token);

        // Assert
        assertFalse(isValid);
    }

}