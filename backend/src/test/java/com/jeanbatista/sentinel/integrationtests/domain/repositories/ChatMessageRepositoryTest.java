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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

    @BeforeEach
    void setup() {
        user = UserMocks.mockEntity(
                "firstName",
                "lastName",
                "1991-08-23",
                List.of(),
                "chatmessagerepositoryusertest@domain.com",
                "password",
                true,
                true
        );
        chat = ChatMocks.mockEntity("Spring", true, null, List.of(), true);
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

}