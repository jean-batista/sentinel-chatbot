package com.jeanbatista.sentinel.unittests.security.jwt;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.InvalidTokenException;
import com.jeanbatista.sentinel.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        String secret = "9a4f2c8d3b7a1e5f8g9h0j1k2l3m4n5o6p7q8r9s0t1u2v3w4x5y6z7a8b9c0d1e";
        long expiration = 3600000; // 1 hour

        ReflectionTestUtils.setField(jwtTokenProvider, "key", secret);
        ReflectionTestUtils.setField(jwtTokenProvider, "validityTimeInMilliseconds", expiration);
        
        // Call init() manually as @PostConstruct is not triggered automatically in unit tests
        ReflectionTestUtils.invokeMethod(jwtTokenProvider, "init");

        // Mock RequestContextHolder for ServletUriComponentsBuilder used in createToken
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServerName("localhost");
        request.setServerPort(8080);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    @DisplayName("Should generate valid token from user details")
    void shouldGenerateValidToken() {
        // Arrange
        UUID id = UUID.randomUUID();
        String fullName = "FistName LastName";
        String username = "email@domain.com";
        Set<UserRole> roles = Set.of(UserRole.ROLE_USER);

        // Act
        UserAuthInfoResponseDto response = jwtTokenProvider.createToken(id, fullName, username, roles);

        // Assert
        assertNotNull(response);
        assertEquals(id, response.id());
        assertEquals(fullName, response.fullName());
        assertEquals(username, response.username());
        assertEquals(roles, response.roles());
        assertNotNull(response.token());
        assertFalse(response.token().isEmpty());
        assertEquals(3, response.token().split("\\.").length, "JWT must have 3 parts separated by dots");
    }

    @Test
    @DisplayName("Should return valid Authentication object from token")
    void shouldGetAuthenticationFromToken() {
        // Arrange
        String username = "email@domain.com";
        UUID id = UUID.randomUUID();
        String fullName = "FirstName LastName";
        Set<UserRole> roles = Set.of(UserRole.ROLE_ADMIN);

        UserAuthInfoResponseDto tokenResponse = jwtTokenProvider.createToken(id, fullName, username, roles);
        String token = tokenResponse.token();

        UserDetails mockUserDetails = mock(UserDetails.class);
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        
        lenient().when(mockUserDetails.getUsername()).thenReturn(username);
        // We use doReturn because getAuthorities signature is bounded
        doReturn(authorities).when(mockUserDetails).getAuthorities();
        when(userDetailsService.loadUserByUsername(username)).thenReturn(mockUserDetails);

        // Act
        Authentication authentication = jwtTokenProvider.getAuthentication(token);

        // Assert
        assertNotNull(authentication);
        assertEquals(mockUserDetails, authentication.getPrincipal());
        assertEquals(authorities, authentication.getAuthorities());
    }

    @Test
    @DisplayName("Should refresh a valid token")
    void shouldRefreshToken() throws InterruptedException {
        // Arrange
        UUID id = UUID.randomUUID();
        String fullName = "FirstName LastName";
        String username = "email@domain.com";
        Set<UserRole> roles = Set.of(UserRole.ROLE_USER);

        UserAuthInfoResponseDto initialResponse = jwtTokenProvider.createToken(id, fullName, username, roles);
        String oldToken = initialResponse.token();

        Thread.sleep(1000);

        // Act
        UserAuthInfoResponseDto newResponse = jwtTokenProvider.refreshToken("Bearer " + oldToken);

        // Assert
        assertNotNull(newResponse);
        assertEquals(id, newResponse.id());
        assertEquals(fullName, newResponse.fullName());
        assertEquals(username, newResponse.username());
        assertEquals(roles, newResponse.roles());
        assertNotNull(newResponse.token());
        assertNotEquals(oldToken, newResponse.token());
    }

    @Test
    @DisplayName("Should throw InvalidTokenException when refreshing token without Bearer prefix")
    void shouldThrowInvalidTokenExceptionWhenRefreshingTokenWithoutBearer() {
        // Arrange
        String tokenWithoutBearer = "invalid.token.here";

        // Act & Assert
        InvalidTokenException exception = assertThrows(InvalidTokenException.class, () -> {
            jwtTokenProvider.refreshToken(tokenWithoutBearer);
        });
        
        assertEquals("Token JWT inválido", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when refreshing invalid token with Bearer prefix")
    void shouldThrowExceptionWhenRefreshingInvalidTokenWithBearer() {
        // Arrange
        String invalidToken = "Bearer invalid.token.here";

        // Act & Assert
        assertThrows(Exception.class, () -> jwtTokenProvider.refreshToken(invalidToken));
    }

    @Test
    @DisplayName("Should validate correct token")
    void shouldValidateToken() {
        // Arrange
        UUID id = UUID.randomUUID();
        String fullName = "FirstName LastName";
        String username = "email@domain.com";
        Set<UserRole> roles = Set.of(UserRole.ROLE_USER);

        UserAuthInfoResponseDto response = jwtTokenProvider.createToken(id, fullName, username, roles);
        String validToken = response.token();

        // Act & Assert
        assertTrue(jwtTokenProvider.validateToken(validToken));
    }

    @Test
    @DisplayName("Should return false when token is expired")
    void shouldReturnFalseForExpiredToken() {
        // Arrange
        ReflectionTestUtils.setField(jwtTokenProvider, "validityTimeInMilliseconds", -1000L); // Negative validity
        ReflectionTestUtils.invokeMethod(jwtTokenProvider, "init");

        UUID id = UUID.randomUUID();
        String fullName = "FirstName LastName";
        String username = "jean.test";
        Set<UserRole> roles = Set.of(UserRole.ROLE_USER);

        UserAuthInfoResponseDto response = jwtTokenProvider.createToken(id, fullName, username, roles);
        String expiredToken = response.token();

        // Act
        boolean isValid = jwtTokenProvider.validateToken(expiredToken);

        // Assert
        assertFalse(isValid);
    }
}