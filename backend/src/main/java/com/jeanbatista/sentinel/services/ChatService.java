package com.jeanbatista.sentinel.services;

import com.jeanbatista.sentinel.clients.DynamicOllamaClientHolder;
import com.jeanbatista.sentinel.domain.enums.MessageRole;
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
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    @Autowired
    private DynamicOllamaClientHolder ollamaClientHolder;

    @Autowired
    private ChatRepository chatRepository;
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatMapper chatMapper;
    
    @Autowired
    private ChatMessageMapper chatMessageMapper;
    
    @Transactional
    public ChatResponseDto createChat(UUID userId, String firstPrompt) {
        User entity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        String title = firstPrompt.length() > 30 ? firstPrompt.substring(0, 27) + "..." : firstPrompt;

        Chat chat = Chat.builder()
                .title(title)
                .user(entity)
                .active(true)
                .build();

        Chat savedChat = chatRepository.save(chat);

        return processMessage(savedChat.getId(), userId, firstPrompt);
    }

    @Transactional
    public ChatResponseDto processMessage(UUID chatId, UUID userId, String userPrompt) {
        Chat chat = chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado"));

        ChatMessage userMsg = ChatMessage.builder()
                .content(userPrompt)
                .role(MessageRole.USER)
                .chat(chat)
                .build();
        chatMessageRepository.save(userMsg);

        List<Message> aiPromptMessages = buildAiContext(chatId, userPrompt);

        String activeModel = ollamaClientHolder.getActiveModel();

        ChatResponse aiResponse = ollamaClientHolder.getChatModel().call(new Prompt(
                aiPromptMessages,
                OllamaChatOptions.builder().model(activeModel).build()
        ));

        Generation result = aiResponse.getResult();

        if(result == null) throw new RuntimeException("Não foi possível receber uma resposta");

        String assistantContent = result.getOutput().getText();

        ChatMessage assistantMsg = ChatMessage.builder()
                .content(assistantContent)
                .role(MessageRole.ASSISTANT)
                .chat(chat)
                .build();
        chatMessageRepository.save(assistantMsg);

        return getChatHistory(chatId, userId);
    }

    @Transactional(readOnly = true)
    public ChatResponseDto getChatHistory(UUID chatId, UUID userId) {
        Chat chat = chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado"));

        List<ChatMessageResponseDto> messages = chatMessageRepository.findAllByChatIdOrderByCreatedAtAsc(chatId)
                .stream()
                .map(chatMessageMapper::toDto)
                .toList();

        return new ChatResponseDto(chat.getId(), chat.getTitle(), chat.getCreatedAt(), messages);
    }

    @Transactional(readOnly = true)
    public List<ChatSummaryResponseDto> findActiveChatsByUserId(UUID userId) {
        List<Chat> list = chatRepository.findAllByUserIdAndActiveTrueOrderByCreatedAtDesc(userId);
        return list.stream().map(chat -> chatMapper.toSummaryDto(chat)).toList();
    }

    @Transactional
    public void updateChatTitle(UUID chatId, UUID userId, String newTitle) {
        Chat chat = chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado"));

        chat.setTitle(newTitle);
        chatRepository.save(chat);
    }

    @Transactional
    public void deactivateChat(UUID chatId, UUID userId) {
        Chat chat = chatRepository.findByIdAndUserIdAndActive(chatId, userId, true)
                .orElseThrow(() -> new ResourceNotFoundException("Chat não encontrado"));

        chat.setActive(false);
        chatRepository.save(chat);
    }

    private List<Message> buildAiContext(UUID chatId, String currentPrompt) {
        List<Message> context = new ArrayList<>();

        chatMessageRepository.findAllByChatIdOrderByCreatedAtAsc(chatId).forEach(msg -> {
            if (msg.getRole() == MessageRole.USER) {
                context.add(new UserMessage(msg.getContent()));
            } else {
                context.add(new AssistantMessage(msg.getContent()));
            }
        });

        if (context.isEmpty() || !context.get(context.size() - 1).getText().equals(currentPrompt)) {
            context.add(new UserMessage(currentPrompt));
        }

        return context;
    }
    
}
