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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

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
        assertFalse(activeUsers.isEmpty());
        assertTrue(activeUsers.get(0).getActive());
        assertTrue(activeUsers.get(activeUsers.size() - 1).getActive());
    }

}