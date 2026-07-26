package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.*;
import com.jeanbatista.sentinel.mappers.UserMapper;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.security.jwt.JwtTokenProvider;
import com.jeanbatista.sentinel.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
    @DisplayName("Should find all users successfully when active is null")
    void shouldFindAllSuccessfullyWhenActiveIsNull() {
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = List.of(user);
        Page<User> page = new PageImpl<>(users, pageable, users.size());

        when(repository.findAll(any(Pageable.class))).thenReturn(page);
        when(mapper.toInfoDto(any(User.class))).thenReturn(responseDto);

        Page<UserInfoResponseDto> result = service.findAll(null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(repository, times(1)).findAll(pageable);
        verify(repository, never()).findAllByActive(anyBoolean(), any(Pageable.class));
    }

    @Test
    @DisplayName("Should find all by active successfully when active is not null")
    void shouldFindAllByActiveSuccessfullyWhenActiveIsNotNull() {
        Pageable pageable = PageRequest.of(0, 10);
        List<User> users = List.of(user);
        Page<User> page = new PageImpl<>(users, pageable, users.size());

        when(repository.findAllByActive(anyBoolean(), any(Pageable.class))).thenReturn(page);
        when(mapper.toInfoDto(any(User.class))).thenReturn(responseDto);

        Page<UserInfoResponseDto> result = service.findAll(true, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(repository, never()).findAll(pageable);
        verify(repository, times(1)).findAllByActive(true, pageable);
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
    @DisplayName("Should throw InvalidPasswordException when actual user password is incorrect")
    void shouldThrowWhenActualUserPasswordIsIncorrect() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("wrongOldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordDto.oldPassword(), user.getPassword())).thenReturn(false);

        Exception exception = assertThrows(
                InvalidPasswordException.class,
                () -> service.updatePassword(userId, passwordDto)
        );

        assertEquals("A senha atual está incorreta", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw InvalidPasswordException when the new user password and user actual password are the same")
    void shouldThrowInvalidPasswordExceptionWhenTheNewUserPasswordAndUserActualPasswordAreTheSame() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("oldPassword", "newPassword");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(passwordDto.oldPassword(), user.getPassword())).thenReturn(true);
        when(passwordEncoder.matches(passwordDto.newPassword(), user.getPassword())).thenReturn(true);

        Exception exception = assertThrows(
                InvalidPasswordException.class,
                () -> service.updatePassword(userId, passwordDto)
        );

        assertEquals("A nova senha não pode ser igual à senha atual", exception.getMessage());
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
    @DisplayName("Should throw InvalidUsernameException when the new user username and user actual username are the same")
    void shouldThrowInvalidUsernameExceptionWhenTheNewUserUsernameAndUserActualUsernameAreTheSame() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto(user.getUsername());
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                InvalidUsernameException.class,
                () -> service.updateUsername(userId, usernameDto)
        );

        assertEquals("Não é possível alterar para o mesmo email", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw EmailAlreadyExistsException when updating to an existing username")
    void shouldThrowEmailAlreadyExistsExceptionWhenUpdatingToAnExistingUsername() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("existing.username@test.com");
        User existingUser = new User();
        
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.findByUsername(usernameDto.username())).thenReturn(Optional.of(existingUser));

        Exception exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> service.updateUsername(userId, usernameDto)
        );

        assertEquals("Email já utilizado, por favor utilize um email válido", exception.getMessage());
        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).findByUsername(usernameDto.username());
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

        assertEquals("Usuário não encontrado com o id " + userId, exception.getMessage());
    }

    @Test
    @DisplayName("Should throw BusinessInactiveUserException when user already is inactive")
    void shouldThrowBusinessInactiveUserExceptionWhenDeactivatingANonExistingUser() {
        user.setActive(false);
        when(repository.findById(any(UUID.class))).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                InactiveUserException.class,
                () -> service.deactivate(userId)
        );

        assertEquals("Usuário já desativado", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should reactivate an existing user successfully")
    void shouldReactivateUserSuccessfully() {
        user.setActive(false);
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.save(any(User.class))).thenReturn(user);

        service.reactivate(userId);

        assertTrue(user.getActive());
        verify(repository, times(1)).findById(userId);
        verify(repository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when reactivating a non existing user")
    void shouldThrowResourceNotFoundExceptionWhenReactivatingANonExistingUser() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.reactivate(userId)
        );

        assertEquals("Usuário não encontrado com o id " + userId, exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessInactiveUserException when user already is activated")
    void shouldThrowBusinessInactiveUserExceptionWhenUserAlreadyIsActivated() {
        user.setActive(true);
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                InactiveUserException.class,
                () -> service.reactivate(userId)
        );

        assertEquals("Usuário já ativo", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should promote a user to admin successfully")
    void shouldPromoteAnUserToAdminSuccessfully() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_USER)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        service.promote(userId);

        assertTrue(user.getRoles().contains(UserRole.ROLE_ADMIN));
        verify(repository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should promote an admin to super admin successfully")
    void shouldPromoteAnAdminToSuperAdminSuccessfully() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_ADMIN)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        service.promote(userId);

        assertTrue(user.getRoles().contains(UserRole.ROLE_SUPER_ADMIN));
        verify(repository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when promoting a non existent user")
    void shouldThrowResourceNotFoundExceptionWhenPromotingANonExistentUser() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.promote(userId)
        );

        assertEquals("Usuário não encontrado com o id " + userId, exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessInactiveUserException when promoting an inactive user")
    void shouldThrowBusinessInactiveUserExceptionWhenPromotingAnInactiveUser() {
        user.setActive(false);
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                InactiveUserException.class,
                () -> service.promote(userId)
        );

        assertEquals("Usuário inativo", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when user is already super admin")
    void shouldThrowBusinessExceptionWhenUserIsAlreadySuperAdmin() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_SUPER_ADMIN)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                BusinessException.class,
                () -> service.promote(userId)
        );

        assertEquals("Este usuário já possui o nível mais alto de acesso e não pode ser promovido", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should demote a super admin to admin successfully")
    void shouldDemoteSuperAdminToAdminSuccessfully() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_SUPER_ADMIN, UserRole.ROLE_ADMIN)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.countByActiveAndRoles(true, UserRole.ROLE_SUPER_ADMIN)).thenReturn(2L);

        service.demote(userId);

        assertFalse(user.getRoles().contains(UserRole.ROLE_SUPER_ADMIN));
        assertTrue(user.getRoles().contains(UserRole.ROLE_ADMIN));
        verify(repository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should demote an admin to user successfully")
    void shouldDemoteAdminToUserSuccessfully() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        service.demote(userId);

        assertFalse(user.getRoles().contains(UserRole.ROLE_ADMIN));
        assertTrue(user.getRoles().contains(UserRole.ROLE_USER));
        verify(repository, times(1)).save(user);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when demoting a non existent user")
    void shouldThrowResourceNotFoundExceptionWhenDemotingNonExistentUser() {
        when(repository.findById(any(UUID.class))).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.demote(userId)
        );

        assertEquals("Usuário não encontrado com o id " + userId, exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessInactiveUserException when demoting an inactive user")
    void shouldThrowBusinessInactiveUserExceptionWhenDemotingInactiveUser() {
        user.setActive(false);
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                InactiveUserException.class,
                () -> service.demote(userId)
        );

        assertEquals("Usuário inativo", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when demoting user without admin role")
    void shouldThrowBusinessExceptionWhenDemotingUserWithoutAdminRole() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_USER)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));

        Exception exception = assertThrows(
                BusinessException.class,
                () -> service.demote(userId)
        );

        assertEquals("Este usuário já possui o nível mais baixo de acesso e não pode ser rebaixado", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when demoting the last super admin")
    void shouldThrowBusinessExceptionWhenDemotingLastSuperAdmin() {
        user.setRoles(new HashSet<>(Set.of(UserRole.ROLE_SUPER_ADMIN, UserRole.ROLE_ADMIN)));
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.countByActiveAndRoles(true, UserRole.ROLE_SUPER_ADMIN)).thenReturn(1L);

        Exception exception = assertThrows(
                BusinessException.class,
                () -> service.demote(userId)
        );

        assertEquals("O sistema deve ter pelo menos um Super Administrador ativo", exception.getMessage());
        verify(repository, never()).save(any(User.class));
    }
}