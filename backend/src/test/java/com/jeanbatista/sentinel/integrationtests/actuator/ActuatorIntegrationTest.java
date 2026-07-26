package com.jeanbatista.sentinel.integrationtests.actuator;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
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
public class ActuatorIntegrationTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;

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

        adminToken = createTestUserAndGetToken("admin.actuator", UserRole.ROLE_ADMIN);
        commonUserToken = createTestUserAndGetToken("user.actuator", UserRole.ROLE_USER);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.ACTUATOR_BASE_PATH)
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
    @DisplayName("Should get health successfully when user is admin")
    void shouldGetHealthSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", adminToken)
                .when()
                .get("/health")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("components"));
        assertTrue(result.contains("groups"));
        assertTrue(result.contains("status"));
    }

    @Test
    @Order(2)
    @DisplayName("Should return forbidden getting health when user is common user")
    void shouldReturnForbiddenGettingHealthWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", commonUserToken)
                .when()
                .get("/health")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should return forbidden getting health when user is not authenticated")
    void shouldReturnForbiddenGettingHealthWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/health")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(4)
    @DisplayName("Should get info successfully when user is admin")
    void shouldGetInfoSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", adminToken)
                .when()
                .get("/info")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("java"));
        assertTrue(result.contains("jvm"));
        assertTrue(result.contains("runtime"));
        assertTrue(result.contains("vendor"));
        assertTrue(result.contains("version"));
        assertTrue(result.contains("os"));
        assertTrue(result.contains("arch"));
        assertTrue(result.contains("name"));
    }

    @Test
    @Order(5)
    @DisplayName("Should return forbidden getting info when user is common user")
    void shouldReturnForbiddenGettingInfoWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", commonUserToken)
                .when()
                .get("/info")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(6)
    @DisplayName("Should return forbidden getting info when user is not authenticated")
    void shouldReturnForbiddenGettingInfoWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/info")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(7)
    @DisplayName("Should get metrics successfully when user is admin")
    void shouldGetMetricsSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", adminToken)
                .when()
                .get("/metrics")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("names"));
    }

    @Test
    @Order(8)
    @DisplayName("Should return forbidden getting metrics when user is common user")
    void shouldReturnForbiddenGettingMetricsWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header("Authorization", commonUserToken)
                .when()
                .get("/metrics")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(9)
    @DisplayName("Should return forbidden getting metrics when user is not authenticated")
    void shouldReturnForbiddenGettingMetricsWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/metrics")
                .then()
                .statusCode(403);
    }

    private String createTestUserAndGetToken(String username, UserRole role) {
        User user = User.builder()
                .firstName("Test")
                .lastName(role.name().replace("ROLE_", ""))
                .username(username)
                .password(passwordEncoder.encode("senha_secreta_123"))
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