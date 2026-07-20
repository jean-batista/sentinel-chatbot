package com.jeanbatista.sentinel.integrationtests.domain.repositories;

import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.ChatRepository;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.ChatMocks;
import com.jeanbatista.sentinel.mocks.UserMocks;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ChatRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ChatRepository chatRepository;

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
                "chatrepositoryusertest@domain.com",
                "password",
                true,
                true
        );
    }

    @Test
    @DisplayName(value = "Should find all Chats by User ID ordered by CreatedAt descending")
    void shouldFindAllByUserIdOrderByCreatedAtDesc() throws InterruptedException {
        // Given
        User savedUser = userRepository.save(user);

        Chat chat1 = ChatMocks.mockEntity("First Chat", true, null, List.of(), true);
        chat1.setUser(savedUser);
        chatRepository.save(chat1);

        Thread.sleep(10);

        Chat chat2 = ChatMocks.mockEntity("Second Chat", true, null, List.of(), true);
        chat2.setUser(savedUser);
        chatRepository.save(chat2);

        // Then
        List<Chat> chats = chatRepository.findAllByUserIdOrderByCreatedAtDesc(savedUser.getId());

        // Assert
        assertNotNull(chats);
        assertEquals(2, chats.size());

        Chat firstChat = chats.get(0);
        assertEquals("Second Chat", firstChat.getTitle());
        assertEquals(savedUser.getId(), firstChat.getUser().getId());

        Chat secondChat = chats.get(1);
        assertEquals("First Chat", secondChat.getTitle());
        assertEquals(savedUser.getId(), secondChat.getUser().getId());

        assertTrue(firstChat.getCreatedAt().isAfter(secondChat.getCreatedAt()) ||
                firstChat.getCreatedAt().isEqual(secondChat.getCreatedAt()));
    }

    @Test
    @DisplayName(value = "Should find all active Chats by User ID ordered by CreatedAt descending")
    void shouldFindAllByUserIdAndActiveTrueOrderByCreatedAtDesc() throws InterruptedException {
        // Given
        User savedUser = userRepository.save(user);

        Chat activeChat = ChatMocks.mockEntity("Active Chat", true, null, List.of(), true);
        activeChat.setUser(savedUser);
        chatRepository.save(activeChat);

        Thread.sleep(10);

        Chat inactiveChat = ChatMocks.mockEntity("Inactive Chat", true, null, List.of(), true);
        inactiveChat.setUser(savedUser);
        inactiveChat.setActive(false);
        chatRepository.save(inactiveChat);

        // Then
        List<Chat> chats = chatRepository.findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(savedUser.getId());

        // Assert
        assertNotNull(chats);
        assertEquals(1, chats.size());

        Chat firstChat = chats.get(0);
        assertEquals("Active Chat", firstChat.getTitle());
        assertEquals(savedUser.getId(), firstChat.getUser().getId());
        assertTrue(firstChat.getActive());
    }

    @Test
    @DisplayName(value = "Should find by chat id and user id")
    void findByIdAndUserId() {
        // Given
        User savedUser = userRepository.save(user);
        Chat chat = ChatMocks.mockEntity("Test Chat", true, null, List.of(), true);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);

        // When
        Optional<Chat> foundChatOpt = chatRepository.findByIdAndUserId(savedChat.getId(), savedUser.getId());
        Optional<Chat> notFoundChatOpt = chatRepository.findByIdAndUserId(savedChat.getId(), UUID.randomUUID());

        // Then
        assertTrue(foundChatOpt.isPresent());
        assertEquals(savedChat.getId(), foundChatOpt.get().getId());
        assertTrue(notFoundChatOpt.isEmpty());
    }

    @Test
    @DisplayName(value = "Should find by chat id and user id and active status")
    void findByIdAndUserIdAndActive() {
        // Given
        User savedUser = userRepository.save(user);
        Chat activeChat = ChatMocks.mockEntity("Active Chat", true, null, List.of(), true);
        activeChat.setUser(savedUser);
        Chat savedActiveChat = chatRepository.save(activeChat);

        // When
        Optional<Chat> foundActiveChat = chatRepository.findByIdAndUserIdAndActive(
                savedActiveChat.getId(), savedUser.getId(), true
        );
        Optional<Chat> notFoundActiveChat = chatRepository.findByIdAndUserIdAndActive(
                savedActiveChat.getId(), savedUser.getId(), false
        );

        // Then
        assertTrue(foundActiveChat.isPresent());
        assertEquals(savedActiveChat.getId(), foundActiveChat.get().getId());
        assertTrue(notFoundActiveChat.isEmpty());
    }

}