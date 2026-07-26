package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.security.details.CustomUserDetails;
import com.jeanbatista.sentinel.security.jwt.JwtTokenProvider;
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
import static org.mockito.Mockito.*;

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
        String tokenWithoutBearer = UserMocks.generateRandomToken(username);
        String token = "Bearer " + tokenWithoutBearer;
        userAuthInfoResponseDto = UserMocks.mockResponseDto(entity.getFirstName(), entity.getLastName(), false);
        Authentication auth = mock(Authentication.class);

        when(jwtTokenProvider.validateToken(tokenWithoutBearer)).thenReturn(true);
        when(jwtTokenProvider.getAuthentication(tokenWithoutBearer)).thenReturn(auth);
        when(auth.getName()).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(entity));
        when(jwtTokenProvider.refreshToken(token)).thenReturn(userAuthInfoResponseDto);

        // Then
        UserAuthInfoResponseDto response = service.refreshToken(token);

        // Assert
        assertNotNull(response);
        assertEquals(userAuthInfoResponseDto.id(), response.id());
        assertEquals(userAuthInfoResponseDto.fullName(), response.fullName());
        assertEquals(userAuthInfoResponseDto.username(), response.username());
        assertEquals(userAuthInfoResponseDto.roles(), response.roles());
        assertEquals(userAuthInfoResponseDto.token(), response.token());

        verify(jwtTokenProvider, times(1)).validateToken(tokenWithoutBearer);
        verify(userRepository, times(1)).findByUsername(username);
        verify(jwtTokenProvider, times(1)).refreshToken(token);
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when trying to refresh with a null token")
    void shouldThrowAnInvalidTokenExceptionWhenTokenIsNull() {
        // Given
        String token = UserMocks.generateRandomToken(null);

        // Then & Assert
        Exception exception = assertThrows(InvalidTokenException.class, () -> service.refreshToken(token));
        assertEquals("Token inválido", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when trying to refresh an invalid token")
    void shouldThrowAnInvalidTokenExceptionWhenTokenIsInvalid() {
        // Given
        String token = "invalid token";

        // Then & Assert
        Exception exception = assertThrows(InvalidTokenException.class, () -> service.refreshToken(token));
        assertEquals("Token inválido", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw resource not found exception when user in token does not exist")
    void shouldThrowResourceNotFoundExceptionWhenUserInTokenDoesNotExist() {
        // Given
        String rawToken = "Bearer validTokenButGhostUser";
        Authentication mockAuth = mock(Authentication.class);

        when(jwtTokenProvider.validateToken("validTokenButGhostUser")).thenReturn(true);
        when(jwtTokenProvider.getAuthentication("validTokenButGhostUser")).thenReturn(mockAuth);
        when(mockAuth.getName()).thenReturn("ghost_user");
        when(userRepository.findByUsername("ghost_user")).thenReturn(Optional.empty());

        // Then & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.refreshToken(rawToken)
        );

        assertEquals("Usuário não encontrado " + mockAuth.getName(), exception.getMessage());
    }

}