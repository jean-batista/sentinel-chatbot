package com.jeanbatista.sentinel.integrationtests.domain.repositories;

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
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test-repository")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setup() {
        user = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "1991-08-23",
                List.of(),
                "user@domain.com",
                "password",
                true,
                true
        );
    }

    @Test
    @DisplayName(value = "Should save User entity")
    void shouldSaveUserEntity() {
        // Then
        User savedUser = userRepository.save(user);

        // Assert
        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals(user.getUsername(), savedUser.getUsername());
        assertEquals(user.getFirstName(), savedUser.getFirstName());
    }

    @Test
    @DisplayName(value = "Should find User by ID")
    void shouldFindUserById() {
        // Given
        User savedUser = userRepository.save(user);

        // Then
        User findedUser = userRepository.findById(savedUser.getId()).get();

        // Assert
        assertNotNull(findedUser);
        assertNotNull(findedUser.getId());
        assertEquals(savedUser.getUsername(), findedUser.getUsername());
        assertEquals(savedUser.getFirstName(), findedUser.getFirstName());
    }

    @Test
    @DisplayName(value = "Should find all Users")
    void shouldFindAllUsers() {
        // Given
        User user1 = UserMocks.mockEntity(
                "first1",
                "last1",
                "1991-08-23",
                List.of(),
                "user1@domain.com",
                "password",
                true,
                true
        );
        userRepository.save(user1);

        User user2 = UserMocks.mockEntity(
                "first2",
                "last2",
                "1991-08-23",
                List.of(),
                "user2@domain.com",
                "password",
                true,
                true
        );
        userRepository.save(user2);

        // Then
        List<User> users = userRepository.findAll();

        // Assert
        assertNotNull(users);
        assertEquals(2, users.size());
    }

    @Test
    @DisplayName(value = "Should update a User")
    void shouldUpdateAUser() {
        // Given
        User savedUser = userRepository.save(user);
        String newFirstName = "UpdatedFirstName";

        // Then
        User findedUser = userRepository.findById(savedUser.getId()).get();
        findedUser.setFirstName(newFirstName);
        User updatedUser = userRepository.save(findedUser);

        // Assert
        assertNotNull(updatedUser);
        assertEquals(savedUser.getId(), updatedUser.getId());
        assertEquals(newFirstName, updatedUser.getFirstName());

        // Verify persistence
        User persistedUser = userRepository.findById(savedUser.getId()).get();
        assertEquals(newFirstName, persistedUser.getFirstName());
    }

    @Test
    @DisplayName(value = "Should delete a User")
    void shouldDeleteAUser() {
        // Given
        User savedUser = userRepository.save(user);

        // Then
        userRepository.deleteById(savedUser.getId());

        // Assert
        Optional<User> deletedUser = userRepository.findById(savedUser.getId());
        assertTrue(deletedUser.isEmpty());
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
    void shouldFindAllByActiveTrue() {
        // Given
        User activeUser = UserMocks.mockEntity(
                "Active",
                "User",
                "1991-08-23",
                List.of(),
                "active@domain.com",
                "password",
                true,
                true
        );
        activeUser.setActive(true);
        userRepository.save(activeUser);

        User inactiveUser = UserMocks.mockEntity(
                "Inactive",
                "User",
                "1991-08-23",
                List.of(),
                "inactive@domain.com",
                "password",
                true,
                true
        );
        inactiveUser.setActive(false);
        userRepository.save(inactiveUser);

        // Then
        List<User> activeUsers = userRepository.findAllByActiveTrue();

        // Assert
        assertNotNull(activeUsers);
        assertEquals(1, activeUsers.size());
        assertEquals("active@domain.com", activeUsers.get(0).getUsername());
        assertTrue(activeUsers.get(0).getActive());
    }
}