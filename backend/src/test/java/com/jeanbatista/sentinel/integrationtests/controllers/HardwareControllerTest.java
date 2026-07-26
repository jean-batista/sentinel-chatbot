package com.jeanbatista.sentinel.integrationtests.controllers;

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
public class HardwareControllerTest extends AbstractIntegrationTest {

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

        adminToken = createTestUserAndGetToken("adminuser", UserRole.ROLE_ADMIN);
        commonUserToken = createTestUserAndGetToken("commonuser", UserRole.ROLE_USER);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.HARDWARE_CONTROLLER_BASE_PATH)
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
    @DisplayName("Should get metrics successfully when user is admin")
    void shouldGetMetricsSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .when()
                .get("/metrics")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("cpuUsagePercentage"));
        assertTrue(result.contains("logicalProcessorCount"));
        assertTrue(result.contains("systemTemperature"));
        assertTrue(result.contains("totalMemoryBytes"));
        assertTrue(result.contains("usedMemoryBytes"));
        assertTrue(result.contains("freeMemoryBytes"));
        assertTrue(result.contains("osName"));
        assertTrue(result.contains("systemUptimeSeconds"));
        assertTrue(result.contains("timestamp"));
    }

    @Test
    @Order(2)
    @DisplayName("Should return forbidden getting the metrics when user is common user")
    void shouldReturnForbiddenGettingTheMetricsWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, commonUserToken)
                .when()
                .get("/metrics")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should return forbidden getting the metrics when user is not authenticated")
    void shouldReturnForbiddenGettingTheMetricsWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/metrics")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(4)
    @DisplayName("Should get active provider successfully when user is admin")
    void shouldGetActiveProviderSuccessfullyWhenUserIsAdmin() {
        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .when()
                .get("/provider")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertNotNull(result);
        assertTrue(result.contains("Provider"));
    }

    @Test
    @Order(5)
    @DisplayName("Should return forbidden getting the provider when user is common user")
    void shouldReturnForbiddenGettingTheProviderWhenUserIsCommonUser() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, commonUserToken)
                .when()
                .get("/provider")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(6)
    @DisplayName("Should return forbidden getting the provider when user is not authenticated")
    void shouldReturnForbiddenGettingTheProviderWhenUserIsNotAuthenticated() {
        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/provider")
                .then()
                .statusCode(403);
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