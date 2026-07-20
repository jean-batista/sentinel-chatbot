package com.jeanbatista.sentinel.unittests.services;

import com.jeanbatista.sentinel.domain.enums.MessageRole;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.ChatMessage;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.ChatMessageRepository;
import com.jeanbatista.sentinel.domain.repositories.ChatRepository;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.response.ChatMessageResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import com.jeanbatista.sentinel.dto.response.ChatSummaryResponseDto;
import com.jeanbatista.sentinel.exceptions.ResourceNotFoundException;
import com.jeanbatista.sentinel.mappers.ChatMapper;
import com.jeanbatista.sentinel.mappers.ChatMessageMapper;
import com.jeanbatista.sentinel.mocks.ChatMocks;
import com.jeanbatista.sentinel.mocks.UserMocks;
import com.jeanbatista.sentinel.services.ChatService;
import com.jeanbatista.sentinel.services.SystemConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    @Mock
    private ChatModel chatModel;

    @Mock
    private ChatRepository chatRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SystemConfigService systemConfigService;

    @Mock
    private ChatMapper chatMapper;

    @Mock
    private ChatMessageMapper chatMessageMapper;

    @InjectMocks
    private ChatService chatService;

    private User user;
    private Chat chat;
    private UUID userId;
    private UUID chatId;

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

        chat = ChatMocks.mockEntity(
                "Test Chat",
                true,
                user,
                null,
                false
        );

        userId = user.getId();
        chatId = chat.getId();

    }

    @Test
    @DisplayName("Should create a chat successfully")
    void shouldCreateChatSuccessfully() {
        String prompt = "This is a test prompt";
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(chatRepository.save(any(Chat.class))).thenReturn(chat);
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.of(chat));
        when(systemConfigService.getConfigValue(eq(SystemConfigKey.ACTIVE_MODEL), anyString()))
                .thenReturn("llama3.2");

        AssistantMessage assistantMessage = new AssistantMessage("AI Response");
        ChatResponse chatResponse = new ChatResponse(List.of(new Generation(assistantMessage)));
        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);
        
        when(chatMessageRepository.findAllByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(new ArrayList<>());
        
        ChatResponseDto result = chatService.createChat(userId, prompt);

        assertNotNull(result);
        verify(userRepository, times(1)).findById(userId);
        verify(chatRepository, times(1)).save(any(Chat.class));
        verify(chatMessageRepository, times(2)).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when creating chat and user is not found")
    void shouldThrowResourceNotFoundExceptionWhenCreatingChatAndUserIsNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.createChat(userId, "Prompt")
        );

        assertEquals("Usuário não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when processing message and chat is not found")
    void shouldThrowResourceNotFoundExceptionWhenProcessingMessageAndChatIsNotFound() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.processMessage(chatId, userId, "Prompt")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when processing message and user is not the chat owner")
    void shouldThrowResourceNotFoundExceptionWhenProcessingMessageAndUserIsNotTheChatOwner() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        chat.setUser(otherUser);
        
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.processMessage(chatId, userId, "Prompt")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when processing message and chat is inactive")
    void shouldThrowResourceNotFoundExceptionWhenProcessingMessageAndChatIsInactive() {
        chat.setActive(false);

        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.processMessage(chatId, userId, "prompt")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should return chat history successfully")
    void shouldReturnChatHistorySuccessfully() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.of(chat));
        
        ChatMessage msg = new ChatMessage();
        msg.setId(UUID.randomUUID());
        when(chatMessageRepository.findAllByChatIdOrderByCreatedAtAsc(chatId)).thenReturn(List.of(msg));
        when(chatMessageMapper.toDto(msg)).thenReturn(
                new ChatMessageResponseDto(msg.getId(), "content", MessageRole.USER, LocalDateTime.now())
        );

        ChatResponseDto result = chatService.getChatHistory(chatId, userId);

        assertNotNull(result);
        assertEquals(1, result.messages().size());
        verify(chatRepository, times(1)).findByIdAndUserIdAndActive(chatId, userId, true);
        verify(chatMessageRepository, times(1)).findAllByChatIdOrderByCreatedAtAsc(chatId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when getting chat history and chat is not found")
    void shouldThrowResourceNotFoundExceptionWhenGettingChatHistoryAndChatIsNotFound() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.getChatHistory(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when getting chat history and user is not the chat owner")
    void shouldThrowResourceNotFoundExceptionWhenGettingChatHistoryAndUserIsNotTheChatOwner() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        chat.setUser(otherUser);

        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.getChatHistory(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when getting chat history and chat is inactive")
    void shouldThrowResourceNotFoundExceptionWhenGettingChatHistoryAndChatIsInactive() {
        chat.setActive(false);
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.getChatHistory(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should return all active chats by user id")
    void shouldReturnAllActiveChatsByUserIdSuccessfully() {
        List<Chat> list = ChatMocks.mockEntityList(10, user, null, false);

        when(chatRepository.findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(any(UUID.class)))
                .thenReturn(list);

        List<ChatSummaryResponseDto> result = chatService.findActiveChatsByUserId(userId);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("Should update chat title successfully")
    void shouldUpdateChatTitleSuccessfully() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.of(chat));

        chatService.updateChatTitle(chatId, userId, "New Title");

        assertEquals("New Title", chat.getTitle());
        verify(chatRepository, times(1)).save(chat);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating title and chat is not found")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingTitleAndChatIsNotFound() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.updateChatTitle(chatId, userId, "Random title")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating chat title and user is not the chat owner")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingChatTitleAndUserIsNotTheChatOwner() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        chat.setUser(otherUser);

        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.updateChatTitle(chatId, userId, "New Title")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating chat title and chat is inactive")
    void shouldThrowResourceNotFoundExceptionWhenUpdatingChatTitleAndChatIsInactive() {
        chat.setActive(false);
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.updateChatTitle(chatId, userId, "Random title")
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should deactivate a chat successfully")
    void shouldDeactivateChatSuccessfully() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.of(chat));

        chatService.deactivateChat(chatId, userId);

        assertFalse(chat.getActive());
        verify(chatRepository, times(1)).save(chat);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deactivating chat and chat is not found")
    void shouldThrowResourceNotFoundExceptionWhenDeactivatingChatAndChatIsNotFound() {
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.deactivateChat(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deactivating chat and user is not the chat owner")
    void shouldThrowResourceNotFoundExceptionWhenDeactivatingChatAndUserIsNotTheChatOwner() {
        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        chat.setUser(otherUser);

        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.deactivateChat(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deactivating chat and chat is inactive")
    void shouldThrowResourceNotFoundExceptionWhenDeactivatingChatAndChatIsInactive() {
        chat.setActive(false);
        when(chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                ResourceNotFoundException.class,
                () -> chatService.deactivateChat(chatId, userId)
        );

        assertEquals("Chat não encontrado", exception.getMessage());
    }

}