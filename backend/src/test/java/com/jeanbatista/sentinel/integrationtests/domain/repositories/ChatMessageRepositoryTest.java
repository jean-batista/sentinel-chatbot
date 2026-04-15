package com.jeanbatista.sentinel.integrationtests.domain.repositories;

import com.jeanbatista.sentinel.domain.enums.MessageRole;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.ChatMessageRepository;
import com.jeanbatista.sentinel.domain.repositories.ChatRepository;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.ChatMessageMocks;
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
public class ChatMessageRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatRepository chatRepository;

    private User user;
    private Chat chat;
    private ChatMessage chatMessage;

    // Save - ID - ALL - Update - Delete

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
        chatMessage = ChatMessageMocks.mockEntity("Message Content", MessageRole.USER, null, true);
    }

    @Test
    @DisplayName(value = "Should save ChatMessage entity")
    void shouldSaveChatMessageEntity() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);
        chatMessage.setChat(savedChat);

        // Then
        ChatMessage savedChatMessage = chatMessageRepository.save(chatMessage);

        // Assert
        assertNotNull(savedChatMessage);
        assertNotNull(savedChatMessage.getId());
        assertNotNull(savedChatMessage.getChat());
        assertNotNull(savedChatMessage.getCreatedAt());
        assertNotNull(savedChatMessage.getRole());
        assertEquals(chatMessage.getContent(), savedChatMessage.getContent());
        assertEquals(chatMessage.getRole(), savedChatMessage.getRole());
        assertEquals(savedChat.getId(), savedChatMessage.getChat().getId());
    }

    @Test
    @DisplayName(value = "Should find ChatMessage by ID")
    void shouldFindChatMessageById() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);
        chatMessage.setChat(savedChat);
        ChatMessage savedChatMessage = chatMessageRepository.save(chatMessage);

        // Then
        ChatMessage findedChatMessage = chatMessageRepository.findById(savedChatMessage.getId()).get();

        // Assert
        assertNotNull(findedChatMessage);
        assertNotNull(findedChatMessage.getId());
        assertNotNull(findedChatMessage.getChat());
        assertNotNull(findedChatMessage.getCreatedAt());
        assertNotNull(findedChatMessage.getRole());
        assertEquals(savedChatMessage.getContent(), findedChatMessage.getContent());
        assertEquals(savedChatMessage.getRole(), findedChatMessage.getRole());
        assertEquals(savedChat.getId(), findedChatMessage.getChat().getId());
    }

    @Test
    @DisplayName(value = "Should find all ChatMessages")
    void shouldFindAllChatMessages() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);

        ChatMessage chatMessage1 = ChatMessageMocks.mockEntity("Message 1", MessageRole.USER, null, true);
        chatMessage1.setChat(savedChat);
        chatMessageRepository.save(chatMessage1);

        ChatMessage chatMessage2 = ChatMessageMocks.mockEntity("Message 2", MessageRole.ASSISTANT, null, true);
        chatMessage2.setChat(savedChat);
        chatMessageRepository.save(chatMessage2);

        // Then
        List<ChatMessage> chatMessages = chatMessageRepository.findAll();

        // Assert
        assertNotNull(chatMessages);
        assertEquals(2, chatMessages.size());

        ChatMessage firstMessage = chatMessages.get(0);
        assertEquals(chatMessage1.getContent(), firstMessage.getContent());
        assertEquals(chatMessage1.getRole(), firstMessage.getRole());
        assertEquals(savedChat.getId(), firstMessage.getChat().getId());

        ChatMessage secondMessage = chatMessages.get(1);
        assertEquals(chatMessage2.getContent(), secondMessage.getContent());
        assertEquals(chatMessage2.getRole(), secondMessage.getRole());
        assertEquals(savedChat.getId(), secondMessage.getChat().getId());
    }

    @Test
    @DisplayName(value = "Should find all ChatMessages by Chat ID ordered by CreatedAt ascending")
    void shouldFindAllByChatIdOrderByCreatedAtAsc() throws InterruptedException {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);

        ChatMessage chatMessage1 = ChatMessageMocks.mockEntity("First Message", MessageRole.USER, null, true);
        chatMessage1.setChat(savedChat);
        chatMessageRepository.save(chatMessage1);

        // A small sleep to guarantee different creation timestamps
        Thread.sleep(10);

        ChatMessage chatMessage2 = ChatMessageMocks.mockEntity("Second Message", MessageRole.ASSISTANT, null, true);
        chatMessage2.setChat(savedChat);
        chatMessageRepository.save(chatMessage2);

        // Then
        List<ChatMessage> chatMessages = chatMessageRepository.findAllByChatIdOrderByCreatedAtAsc(savedChat.getId());

        // Assert
        assertNotNull(chatMessages);
        assertEquals(2, chatMessages.size());

        ChatMessage firstMessage = chatMessages.get(0);
        assertEquals("First Message", firstMessage.getContent());
        assertEquals(MessageRole.USER, firstMessage.getRole());
        assertEquals(savedChat.getId(), firstMessage.getChat().getId());

        ChatMessage secondMessage = chatMessages.get(1);
        assertEquals("Second Message", secondMessage.getContent());
        assertEquals(MessageRole.ASSISTANT, secondMessage.getRole());
        assertEquals(savedChat.getId(), secondMessage.getChat().getId());
    }

    @Test
    @DisplayName(value = "Should update an ChatMessage")
    void shouldUpdateAnChatMessage() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);
        chatMessage.setChat(savedChat);
        ChatMessage savedChatMessage = chatMessageRepository.save(chatMessage);
        String newContent = "Updated Message Content";
        MessageRole newRole = MessageRole.ASSISTANT;

        // Then
        ChatMessage findedChatMessage = chatMessageRepository.findById(savedChatMessage.getId()).get();
        findedChatMessage.setContent(newContent);
        findedChatMessage.setRole(newRole);
        ChatMessage updatedChatMessage = chatMessageRepository.save(findedChatMessage);

        // Assert
        assertNotNull(updatedChatMessage);
        assertEquals(savedChatMessage.getId(), updatedChatMessage.getId());
        assertEquals(newContent, updatedChatMessage.getContent());
        assertEquals(newRole, updatedChatMessage.getRole());
        assertEquals(savedChat.getId(), updatedChatMessage.getChat().getId());
    }

    @Test
    @DisplayName(value = "Should delete an ChatMessage")
    void shouldDeleteAnChatMessage() {
        // Given
        User savedUser = userRepository.save(user);
        chat.setUser(savedUser);
        Chat savedChat = chatRepository.save(chat);
        chatMessage.setChat(savedChat);
        ChatMessage savedChatMessage = chatMessageRepository.save(chatMessage);

        assertEquals(1, chatMessageRepository.count());

        // Then
        chatMessageRepository.deleteById(savedChatMessage.getId());

        // Assert
        Optional<ChatMessage> deletedChatMessage = chatMessageRepository.findById(savedChatMessage.getId());
        assertTrue(deletedChatMessage.isEmpty());
    }

}