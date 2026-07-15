package com.jeanbatista.sentinel.integrationtests.domain.repositories;

import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.UserMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        user = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "1991-08-23",
                List.of(),
                "userrepositoryusertest@domain.com",
                "password",
                true,
                true
        );
    }

    @Test
    @DisplayName(value = "Should find User by Username")
    void shouldFindUserByUsername() {
        // Given
        User savedUser = userRepository.save(user);

        // Then
        Optional<User> findedUserOpt = userRepository.findByUsername(savedUser.getUsername());

        // Assert
        assertTrue(findedUserOpt.isPresent());
        User findedUser = findedUserOpt.get();
        assertEquals(savedUser.getId(), findedUser.getId());
        assertEquals(savedUser.getUsername(), findedUser.getUsername());
    }

    @Test
    @DisplayName(value = "Should return true if User exists by Username")
    void shouldReturnTrueIfExistsByUsername() {
        // Given
        User savedUser = userRepository.save(user);

        // Then
        boolean exists = userRepository.existsByUsername(savedUser.getUsername());

        // Assert
        assertTrue(exists);
    }

    @Test
    @DisplayName(value = "Should return false if User does not exist by Username")
    void shouldReturnFalseIfNotExistsByUsername() {
        // Then
        boolean exists = userRepository.existsByUsername("nonexistent@domain.com");

        // Assert
        assertFalse(exists);
    }

    @Test
    @DisplayName(value = "Should find all active Users")
    void shouldFindAllByActive() {
        // Given
        User activeUser = UserMocks.mockEntity(
                "Active", "User", "1991-08-23", List.of(),
                "active@domain.com", "password", true, true
        );
        userRepository.save(activeUser);

        User inactiveUser = UserMocks.mockEntity(
                "Inactive", "User", "1991-08-23", List.of(),
                "inactive@domain.com", "password", true, true
        );
        inactiveUser.setActive(false);
        userRepository.save(inactiveUser);

        // Then
        Page<User> activeUsersPage = userRepository.findAllByActive(true, Pageable.unpaged());

        // Assert
        assertNotNull(activeUsersPage);
        assertEquals(1, activeUsersPage.getTotalElements());
        assertEquals(activeUser.getUsername(), activeUsersPage.getContent().get(0).getUsername());
    }

    @Test
    @DisplayName("Should count active users by roles considering role hierarchy")
    void shouldCountActiveUsersByRoles() {
        // Given

        User superAdmin = User.builder()
                .firstName("Super").lastName("Admin").username("super@test.com").password("pass")
                .birthDate(LocalDate.now().minusYears(20)).active(true)
                .roles(new HashSet<>(Set.of(UserRole.ROLE_SUPER_ADMIN, UserRole.ROLE_ADMIN, UserRole.ROLE_USER)))
                .build();
        userRepository.save(superAdmin);

        User adminUser = User.builder()
                .firstName("Admin").lastName("User").username("admin@test.com").password("pass")
                .birthDate(LocalDate.now().minusYears(20)).active(true)
                .roles(new HashSet<>(Set.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER)))
                .build();
        userRepository.save(adminUser);

        User regularUser = User.builder()
                .firstName("Regular").lastName("User").username("user@test.com").password("pass")
                .birthDate(LocalDate.now().minusYears(20)).active(true)
                .roles(new HashSet<>(Set.of(UserRole.ROLE_USER)))
                .build();
        userRepository.save(regularUser);

        User inactiveAdmin = User.builder()
                .firstName("Inactive").lastName("Admin").username("inactive@test.com").password("pass")
                .birthDate(LocalDate.now().minusYears(20)).active(false)
                .roles(new HashSet<>(Set.of(UserRole.ROLE_ADMIN, UserRole.ROLE_USER)))
                .build();
        userRepository.save(inactiveAdmin);

        // Then
        long superAdminCount = userRepository.countByActiveAndRoles(true, UserRole.ROLE_SUPER_ADMIN);
        long adminCount = userRepository.countByActiveAndRoles(true, UserRole.ROLE_ADMIN);
        long userCount = userRepository.countByActiveAndRoles(true, UserRole.ROLE_USER);

        // Assert
        assertEquals(1, superAdminCount, "Should be one active super admin");
        assertEquals(2, adminCount, "Should be two active admins (super admin + admin)");
        assertEquals(3, userCount, "Should be three active users (super admin + admin + user)");
    }
}