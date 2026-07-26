package com.jeanbatista.sentinel.integrationtests.controllers;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.enums.SystemConfigKey;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.SystemConfig;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.SystemConfigRepository;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.SystemConfigRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.security.jwt.JwtTokenProvider;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SystemConfigControllerTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String commonUserToken;

    @BeforeEach
    void setup() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        userRepository.deleteAll();
        systemConfigRepository.deleteAll();

        adminToken = createTestUserAndGetToken("admin.config", UserRole.ROLE_ADMIN);
        commonUserToken = createTestUserAndGetToken("user.config", UserRole.ROLE_USER);

        SystemConfig config = new SystemConfig();
        config.setConfigKey(SystemConfigKey.OLLAMA_ENDPOINT);
        config.setConfigValue("http://localhost:11434");
        systemConfigRepository.save(config);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.SYSTEM_CONFIG_CONTROLLER_BASE_PATH)
                .setPort(TestConfigs.SERVER_PORT)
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
    @DisplayName("Should get all configs successfully when user is admin")
    void shouldGetAllConfigsSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("id"));
        assertTrue(result.contains("configKey"));
        assertTrue(result.contains("configValue"));
        assertTrue(result.contains("updatedAt"));
    }

    @Test
    @Order(2)
    @DisplayName("Should return forbidden getting all configs when user is common user")
    void shouldReturnForbiddenGettingAllConfigsWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, commonUserToken)
                .when()
                .get()
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should return forbidden getting all configs when user is not authenticated")
    void shouldReturnForbiddenGettingAllConfigsWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get()
                .then()
                .statusCode(403);
    }

    @Test
    @Order(4)
    @DisplayName("Should get config value successfully when user is admin")
    void shouldGetConfigValueSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .when()
                .get("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
    }

    @Test
    @Order(5)
    @DisplayName("Should return forbidden getting config value when user is common user")
    void shouldReturnForbiddenGettingConfigValueWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, commonUserToken)
                .when()
                .get("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(6)
    @DisplayName("Should return forbidden getting config value when user is not authenticated")
    void shouldReturnForbiddenGettingConfigValueWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(7)
    @DisplayName("Should update config value successfully when user is admin")
    void shouldUpdateConfigValueSuccessfullyWhenUserIsAdmin() {
        SystemConfigRequestDto updateRequest = new SystemConfigRequestDto(
                SystemConfigKey.OLLAMA_ENDPOINT, "http://192.168.1.100:11434"
        );

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .body(updateRequest)
                .when()
                .put("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(204);
    }

    @Test
    @Order(8)
    @DisplayName("Should return forbidden updating config value when user is common user")
    void shouldReturnForbiddenUpdatingConfigValueWhenUserIsCommonUser() {
        SystemConfigRequestDto updateRequest = new SystemConfigRequestDto(
                SystemConfigKey.OLLAMA_ENDPOINT, "http://hacker-endpoint"
        );

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, commonUserToken)
                .body(updateRequest)
                .when()
                .put("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(9)
    @DisplayName("Should return forbidden updating config value when user is not authenticated")
    void shouldReturnForbiddenUpdatingConfigValueWhenUserIsNotAuthenticated() {
        SystemConfigRequestDto updateRequest = new SystemConfigRequestDto(
                SystemConfigKey.OLLAMA_ENDPOINT, "http://hacker-endpoint"
        );

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(updateRequest)
                .when()
                .put("/OLLAMA_ENDPOINT")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(10)
    @DisplayName("Should return an exception when configuration is not found for key")
    void shouldReturnAnExceptionWhenConfigurationIsNotFoundForKey() {
        SystemConfigRequestDto updateRequest = new SystemConfigRequestDto(
                SystemConfigKey.ACTIVE_MODEL, "llama3.2:3b"
        );

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .body(updateRequest)
                .when()
                .put("/ACTIVE_MODEL")
                .then()
                .statusCode(404);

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
}