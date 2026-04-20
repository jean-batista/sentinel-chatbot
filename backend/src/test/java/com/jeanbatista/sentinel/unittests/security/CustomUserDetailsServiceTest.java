package com.jeanbatista.sentinel.unittests.security;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.security.CustomUserDetails;
import com.jeanbatista.sentinel.security.CustomUserDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Unit Test: CustomUserDetailsService")
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("Should load user by username successfully")
    void shouldLoadUserByUsernameSuccessfully() {
        // Arrange

        // Roles admin and common user are included in the mock
        User user = UserMocks.mockEntity(
                "FirstName",
                "LastName",
                "2000-05-22",
                null,
                "email@domain.com",
                "MySecurePassword",
                true,
                false
        );

        when(userRepository.findByUsername(user.getUsername())).thenReturn(Optional.of(user));

        // Act
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(user.getUsername());

        // Assert
        assertNotNull(userDetails);
        assertInstanceOf(CustomUserDetails.class, userDetails);

        CustomUserDetails customDetails = (CustomUserDetails) userDetails;
        assertEquals(user.getUsername(), customDetails.getUsername());
        assertEquals(user.getId(), customDetails.getId());
        assertEquals("FirstName LastName", customDetails.getFullName());
        assertTrue(customDetails.isEnabled());
        assertTrue(customDetails.getAuthorities().stream()
                .anyMatch(a -> Objects.equals(a.getAuthority(), "ROLE_ADMIN")));

        verify(userRepository, times(1)).findByUsername(user.getUsername());
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Arrange
        String username = "email@domain.com";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername(username);
        });

        verify(userRepository, times(1)).findByUsername(username);
    }
}
