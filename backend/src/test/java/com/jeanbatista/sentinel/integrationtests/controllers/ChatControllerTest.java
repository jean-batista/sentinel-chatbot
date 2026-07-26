package com.jeanbatista.sentinel.integrationtests.controllers;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.Chat;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.ChatRepository;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.ChatMessageRequestDto;
import com.jeanbatista.sentinel.dto.request.UpdateChatTitleRequestDto;
import com.jeanbatista.sentinel.dto.response.ChatResponseDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.security.jwt.JwtTokenProvider;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ChatControllerTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;

    @LocalServerPort
    protected Integer port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private ChatModel chatModel;

    private String userToken;
    private String intruderToken;
    private User savedUser;

    @BeforeEach
    public void setup() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        chatRepository.deleteAll();
        userRepository.deleteAll();

        userToken = createTestUserAndGetToken("chat.owner", UserRole.ROLE_USER);
        savedUser = userRepository.findByUsername("chat.owner").orElseThrow();

        intruderToken = createTestUserAndGetToken("chat.intruder", UserRole.ROLE_USER);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.CHAT_CONTROLLER_BASE_PATH)
                .setPort(this.port)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @Order(1)
    @DisplayName("Should create a chat successfully when user is authenticated")
    void shouldCreateAChatSuccessfullyWhenUserIsAuthenticated() {
        mockChatModelResponse("Olá! Como posso ajudar hoje?");
        ChatMessageRequestDto chatMessageRequestDto = new ChatMessageRequestDto("Hello, IA!");

        ChatResponseDto chatResponse = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(chatMessageRequestDto)
                .when()
                .post("/create")
                .then()
                .statusCode(201)
                .extract()
                .body()
                .as(ChatResponseDto.class);

        assertNotNull(chatResponse.id());
        assertNotNull(chatResponse.title());
        assertEquals(2, chatResponse.messages().size());
        assertEquals("Olá! Como posso ajudar hoje?", chatResponse.messages().get(1).content());

        verify(chatModel, times(1)).call(any(Prompt.class));
    }

    @Test
    @Order(2)
    @DisplayName("Should throw an exception when creating a chat without authentication")
    void shouldThrowExceptionWhenCreatingChatWithoutAuth() {
        given().spec(specification)
                .contentType(ContentType.TEXT)
                .body("Hello")
                .when()
                .post("/create")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should process a message successfully when chat is active")
    void shouldProcessMessageSuccessfullyWhenChatIsActive() {
        Chat chat = createActiveChatInDatabase();
        mockChatModelResponse("Resposta da IA mockada.");
        ChatMessageRequestDto chatMessageRequestDto = new ChatMessageRequestDto("Minha nova pergunta.");

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(chatMessageRequestDto)
                .when()
                .post("/{chatId}/messages", chat.getId())
                .then()
                .statusCode(200)
                .body("messages.size()", is(2))
                .body("messages[1].content", is("Resposta da IA mockada."));
    }

    @Test
    @Order(4)
    @DisplayName("Should throw an exception when intruder tries to message")
    void shouldThrowAnExceptionWhenIntruderTriesToMessage() {
        Chat chat = createActiveChatInDatabase();
        ChatMessageRequestDto chatMessageRequestDto = new ChatMessageRequestDto("Vou hackear este chat!");

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, intruderToken)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(chatMessageRequestDto)
                .when()
                .post("/{chatId}/messages", chat.getId())
                .then()
                .statusCode(404);
    }

    @Test
    @Order(5)
    @DisplayName("Should throw an exception when chat is deactivated")
    void shouldThrowAnExceptionWhenChatIsDeactivated() {
        Chat chat = createActiveChatInDatabase();
        chat.setActive(false);
        chatRepository.save(chat);
        ChatMessageRequestDto chatMessageRequestDto = new ChatMessageRequestDto("Tentando conversar com chat inativo.");

        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(chatMessageRequestDto)
                .when()
                .post("/{chatId}/messages", chat.getId())
                .then()
                .statusCode(404)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("Chat não encontrado", response.message());
    }

    @Test
    @Order(6)
    @DisplayName("Should get chat history successfully when chat is active")
    void shouldGetChatHistorySuccessfullyWhenChatIsActive() {
        Chat chat = createActiveChatInDatabase();

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .when()
                .get("/{chatId}/history", chat.getId())
                .then()
                .statusCode(200)
                .body("id", is(chat.getId().toString()))
                .body("title", is("Sessão de Teste"));
    }

    @Test
    @Order(7)
    @DisplayName("Should find active chats by user id when chat is active")
    void shouldFindActiveChatsByUserIdWhenChatIsActive() {
        createActiveChatInDatabase();

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .when()
                .get("/{userId}", savedUser.getId())
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].title", is("Sessão de Teste"));
    }

    @Test
    @Order(8)
    @DisplayName("Should update chat title successfully when chat is active")
    void shouldUpdateChatTitleSuccessfullyWhenChatIsActive() {
        Chat chat = createActiveChatInDatabase();
        UpdateChatTitleRequestDto requestDto = new UpdateChatTitleRequestDto("Novo Título Maneiro");

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(requestDto)
                .when()
                .patch("/{chatId}/title", chat.getId())
                .then()
                .statusCode(204);

        Chat updated = chatRepository.findById(chat.getId()).orElseThrow();
        assertEquals("Novo Título Maneiro", updated.getTitle());
    }

    @Test
    @Order(9)
    @DisplayName("Should deactivate chat successfully when chat is active")
    void shouldDeactivateChatSuccessfullyWhenChatIsActive() {
        Chat chat = createActiveChatInDatabase();

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .when()
                .delete("/{chatId}/deactivate", chat.getId())
                .then()
                .statusCode(204);

        Chat updated = chatRepository.findById(chat.getId()).orElseThrow();
        assertFalse(updated.getActive());
    }

    private String createTestUserAndGetToken(String username, UserRole role) {
        User user = User.builder()
                .firstName("Test")
                .lastName(role.name().replace("ROLE_", ""))
                .username(username)
                .password(passwordEncoder.encode("password"))
                .birthDate(LocalDate.of(2000, 1, 1))
                .active(true)
                .roles(Set.of(role))
                .build();

        user = userRepository.save(user);

        UserAuthInfoResponseDto authDto = jwtTokenProvider.createToken(
                user.getId(),
                user.getFirstName() + " " + user.getLastName(),
                user.getUsername(),
                user.getRoles()
        );

        return "Bearer " + authDto.token();
    }

    private void mockChatModelResponse(String responseText) {
        Generation generation = new Generation(new AssistantMessage(responseText));
        ChatResponse chatResponse = new ChatResponse(List.of(generation));
        when(chatModel.call(any(Prompt.class))).thenReturn(chatResponse);
    }

    private Chat createActiveChatInDatabase() {
        Chat chat = Chat.builder()
                .title("Sessão de Teste")
                .user(savedUser)
                .active(true)
                .build();
        return chatRepository.save(chat);
    }
}