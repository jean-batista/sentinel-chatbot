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
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test-repository")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ChatRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private Chat chat;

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
        chat = ChatMocks.mockEntity("Spring", true, null, List.of(), true);
    }

    @Test
    @DisplayName(value = "Should save Chat entity")
    void shouldSaveChatEntity() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);

        // Then
        Chat savedChat = chatRepository.save(chat);

        // Assert
        assertNotNull(savedChat);
        assertNotNull(savedChat.getId());
        assertNotNull(savedChat.getUser());
        assertNotNull(savedChat.getCreatedAt());
        assertEquals(chat.getTitle(), savedChat.getTitle());
        assertEquals(savedUser.getId(), savedChat.getUser().getId());
    }

    @Test
    @DisplayName(value = "Should find Chat by ID")
    void shouldFindChatById() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);

        // Then
        Chat findedChat = chatRepository.findById(savedChat.getId()).get();

        // Assert
        assertNotNull(findedChat);
        assertNotNull(findedChat.getId());
        assertNotNull(findedChat.getUser());
        assertNotNull(findedChat.getCreatedAt());
        assertEquals(savedChat.getTitle(), findedChat.getTitle());
        assertEquals(savedUser.getId(), findedChat.getUser().getId());
    }

    @Test
    @DisplayName(value = "Should find all Chats")
    void shouldFindAllChats() {
        // Given
        User savedUser = userRepository.save(user);

        Chat chat1 = ChatMocks.mockEntity("Chat 1", true, null, List.of(), true);
        chat1.setUser(savedUser);
        chatRepository.save(chat1);

        Chat chat2 = ChatMocks.mockEntity("Chat 2", true, null, List.of(), true);
        chat2.setUser(savedUser);
        chatRepository.save(chat2);

        // Then
        List<Chat> chats = chatRepository.findAll();

        // Assert
        assertNotNull(chats);
        assertEquals(2, chats.size());
    }

    @Test
    @DisplayName(value = "Should update a Chat")
    void shouldUpdateAChat() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);
        String newTitle = "Updated Chat Title";

        // Then
        Chat findedChat = chatRepository.findById(savedChat.getId()).get();
        findedChat.setTitle(newTitle);
        Chat updatedChat = chatRepository.save(findedChat);

        // Assert
        assertNotNull(updatedChat);
        assertEquals(savedChat.getId(), updatedChat.getId());
        assertEquals(newTitle, updatedChat.getTitle());

        // Verify persistence
        Chat persistedChat = chatRepository.findById(savedChat.getId()).get();
        assertEquals(newTitle, persistedChat.getTitle());
    }

    @Test
    @DisplayName(value = "Should delete a Chat")
    void shouldDeleteAChat() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);

        // Then
        chatRepository.deleteById(savedChat.getId());

        // Assert
        Optional<Chat> deletedChat = chatRepository.findById(savedChat.getId());
        assertTrue(deletedChat.isEmpty());
    }

    @Test
    @DisplayName(value = "Should find all Chats by User ID ordered by CreatedAt descending")
    void shouldFindAllByUserIdOrderByCreatedAtDesc() throws InterruptedException {
        // Given
        User savedUser = userRepository.save(user);

        Chat chat1 = ChatMocks.mockEntity("First Chat", true, null, List.of(), true);
        chat1.setUser(savedUser);
        chatRepository.save(chat1);

        // A small sleep to guarantee different creation timestamps
        Thread.sleep(10);

        Chat chat2 = ChatMocks.mockEntity("Second Chat", true, null, List.of(), true);
        chat2.setUser(savedUser);
        chatRepository.save(chat2);

        // Then
        List<Chat> chats = chatRepository.findAllByUserIdOrderByCreatedAtDesc(savedUser.getId());

        // Assert
        assertNotNull(chats);
        assertEquals(2, chats.size());

        // Expected order: chat2 (newest) first, chat1 (oldest) second
        Chat firstChat = chats.get(0);
        assertEquals("Second Chat", firstChat.getTitle());
        assertEquals(savedUser.getId(), firstChat.getUser().getId());

        Chat secondChat = chats.get(1);
        assertEquals("First Chat", secondChat.getTitle());
        assertEquals(savedUser.getId(), secondChat.getUser().getId());

        assertTrue(firstChat.getCreatedAt().isAfter(secondChat.getCreatedAt()) || firstChat.getCreatedAt().isEqual(secondChat.getCreatedAt()));
    }

    @Test
    @DisplayName(value = "Should find all active Chats by User ID ordered by CreatedAt descending")
    void shouldFindAllByUserIdAndActiveTrueOrderByCreatedAtDesc() throws InterruptedException {
        // Given
        User savedUser = userRepository.save(user);

        Chat activeChat = ChatMocks.mockEntity("Active Chat", true, null, List.of(), true);
        activeChat.setUser(savedUser);
        chatRepository.save(activeChat);

        // A small sleep to guarantee different creation timestamps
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
}