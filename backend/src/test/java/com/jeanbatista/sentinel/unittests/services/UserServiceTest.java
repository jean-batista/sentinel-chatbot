package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.BusinessException;
import com.jeanbatista.sentinel.exceptions.EmailAlreadyExistsException;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.mappers.UserMapper;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import com.jeanbatista.sentinel.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    private User user;
    private UserInfoRequestDto requestDto;
    private UserInfoResponseDto responseDto;
    private UserAuthInfoResponseDto authDto;
    private UserProfileUpdateRequestDto profileUpdateDto;
    private UUID userId;

    @BeforeEach
    void setUp() {
        
        user = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "2000-01-01",
                null,
                "username",
                "encoded_password",
                true,
                false
        );
        userId = user.getId();
        
        requestDto = UserMocks.mockRequestDto(
                "firstName",
                "lastName",
                "2000-01-01", 
                "username", 
                "encoded_password"
        );
        
        responseDto = UserMocks.mockResponseDto(
                "firstName lastName",
                "username",
                "2000-01-01",
                true,
                false
        );

        authDto = UserMocks.mockResponseDto(
                "fullname",
                "username@domain.com",
                false
        );

        profileUpdateDto = UserMocks.mockRequestDto(
                "firstName",
                "lastName",
                "2000-01-01"
        );
    }

    @Test
    @DisplayName("Should save a new user successfully")
    void shouldSaveANewUserSuccessfully() {
        when(mapper.toEntity(requestDto)).thenReturn(user);
        when(passwordEncoder.encode(requestDto.password())).thenReturn("encoded_password");
        when(repository.save(any(User.class))).thenReturn(user);
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        UserInfoResponseDto result = service.save(requestDto);

        assertNotNull(result);
        assertEquals(responseDto.id(), result.id());
        verify(mapper, times(1)).toEntity(requestDto);
        verify(passwordEncoder, times(1)).encode(requestDto.password());
        verify(repository, times(1)).save(any(User.class));
        verify(mapper, times(1)).toInfoDto(user);
    }

    @Test
    @DisplayName("Should throw an EmailAlreadyExistsException when saving an user with existing email")
    void shouldThrowAnEmailAlreadyExistsExceptionWhenSavingAnUserWithExistingEmail() {
        when(repository.findByUsername(any(String.class))).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.save(requestDto)
        );

        assertEquals("Email já utilizado, por favor utilize um email válido", exception.getMessage());
    }

    @Test
    @DisplayName("Should find a user by ID successfully")
    void shouldFindAUserByIdSuccessfully() {
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        UserInfoResponseDto result = service.findById(userId);

        assertNotNull(result);
        assertEquals(responseDto.id(), result.id());
        verify(repository, times(1)).findById(userId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user ID is not found")
    void shouldThrowResourceNotFoundExceptionWhenUserIdIsNotFound() {
        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(userId));
        verify(repository, times(1)).findById(userId);
    }

    @Test
    @DisplayName("Should find a user by username successfully")
    void shouldFindAUserByUsernameSuccessfully() {
        when(repository.findByUsername("username")).thenReturn(Optional.of(user));
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        UserInfoResponseDto result = service.findByUsername("username");

        assertNotNull(result);
        assertEquals(responseDto.username(), result.username());
        verify(repository, times(1)).findByUsername("username");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when username is not found")
    void shouldThrowResourceNotFoundExceptionWhenUsernameIsNotFound() {
        when(repository.findByUsername("username")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findByUsername("username"));
        verify(repository, times(1)).findByUsername("username");
    }

    @Test
    @DisplayName("Should return a list of all users successfully")
    void shouldReturnAListOfAllUsersSuccessfully() {
        when(repository.findAll()).thenReturn(List.of(user));
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        List<UserInfoResponseDto> result = service.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return a list of active users successfully")
    void shouldReturnAListOfActiveUsersSuccessfully() {
        when(repository.findAllByActiveTrue()).thenReturn(List.of(user));
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        List<UserInfoResponseDto> result = service.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(repository, times(1)).findAllByActiveTrue();
    }

    @Test
    @DisplayName("Should update an existing user successfully")
    void shouldUpdateAnExistingUserSuccessfully() {
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);
        when(mapper.toInfoDto(user)).thenReturn(responseDto);

        UserInfoResponseDto result = service.update(userId, profileUpdateDto);

        assertNotNull(result);
        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating a non-existent user")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingANonExistentUser() {
        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(userId, profileUpdateDto));
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user password successfully when user exists")
    void shouldUpdateUserPasswordWhenUserExists() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("oldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordDto.oldPassword(), user.getPassword())).thenReturn(true);
        when(passwordEncoder.matches(passwordDto.newPassword(), user.getPassword())).thenReturn(false);
        when(passwordEncoder.encode(passwordDto.newPassword())).thenReturn("encoded_new_password");

        service.updatePassword(userId, passwordDto);

        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).save(user);
        assertEquals("encoded_new_password", user.getPassword());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating the password of a non-existent user")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingThePasswordOfANonExistentUser() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("oldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.updatePassword(userId, passwordDto));

        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when actual user password is incorrect")
    void shouldThrowBusinessExceptionWhenActualUserPasswordIsIncorrect() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("wrongOldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordDto.oldPassword(), user.getPassword())).thenReturn(false);

        Exception exception = assertThrows(BusinessException.class, () -> service.updatePassword(userId, passwordDto));

        assertEquals("A senha atual está incorreta.", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when the new user password and user actual password are the same")
    void shouldThrowBusinessExceptionWhenTheNewUserPasswordAndUserActualPasswordAreTheSame() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("oldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordDto.oldPassword(), user.getPassword())).thenReturn(true);
        when(passwordEncoder.matches(passwordDto.newPassword(), user.getPassword())).thenReturn(true);

        Exception exception = assertThrows(BusinessException.class, () -> service.updatePassword(userId, passwordDto));

        assertEquals("A nova senha não pode ser igual à senha atual.", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user username successfully when user exists")
    void shouldUpdateUserUsernameSuccessfullyWhenUserExists() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("new.username");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.createToken(any(), any(), any(), any())).thenReturn(authDto);

        UserAuthInfoResponseDto result = service.updateUsername(userId, usernameDto);

        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).save(user);
        verify(jwtTokenProvider, times(1)).createToken(any(), any(), any(), any());
        assertEquals("new.username", user.getUsername());
        assertNotNull(result);
        assertEquals(authDto, result);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating the username of a non-existent user")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingTheUsernameOfANonExistentUser() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("new.username");
        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.updateUsername(userId, usernameDto));

        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when the new user username and user actual username are the same")
    void shouldThrowBusinessExceptionWhenTheNewUserUsernameAndUserActualUsernameAreTheSame() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto(user.getUsername());
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(BusinessException.class, () -> service.updateUsername(userId, usernameDto));

        assertEquals("Não é possível alterar para o mesmo email", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should deactivate an existing user successfully")
    void shouldDeactivateAnExistingUserSuccessfully() {
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);

        service.deactivate(userId);

        assertFalse(user.getActive());
        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw an ResourceNotFoundException when deactivating a non existing user")
    void shouldThrowAnResourceNotFoundExceptionWhenDeactivatingANonExistingUser() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.deactivate(userId)
        );

        assertEquals("User not found with id " + userId, exception.getMessage());
    }
}