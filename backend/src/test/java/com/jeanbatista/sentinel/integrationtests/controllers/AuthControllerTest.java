package com.jeanbatista.sentinel.integrationtests.controllers;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserCredentialsRequestDto;
import com.jeanbatista.sentinel.dto.request.UserInfoRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.UserMocks;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthControllerTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;

    @Autowired
    private UserRepository userRepository;

    private UserInfoRequestDto userInfoRequestDto;
    private UserCredentialsRequestDto userCredentialsRequestDto;

    @BeforeEach
    void setup() {
        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.AUTH_CONTROLLER_BASE_PATH)
                .setPort(TestConfigs.SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();
    }

    @Test
    @Order(11)
    @DisplayName("Should login an user when credentials are correct")
    void shouldLoginAnUserWhenCredentialsAreCorrect() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user@domain.com", "password");

        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        assertNotNull(result);
        assertNotNull(result.id());
        assertNotNull(result.fullName());
        assertEquals(userCredentialsRequestDto.username(), result.username());
        assertNotNull(result.roles());
        assertFalse(result.roles().isEmpty());
        assertNotNull(result.token());
    }

    @Test
    @Order(8)
    @DisplayName("Should throw an exception when user credentials is empty")
    void shouldThrowAnExceptionWhenUserCredentialsAreIncorrect() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("", "");

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("O nome de usuário não pode ser vazio"));
        assertTrue(response.message().contains("O nome de usuário deve ter entre 4 e 50 caracteres"));
        assertTrue(response.message().contains("A senha não pode ser vazia"));
        assertTrue(response.message().contains("A senha deve ter no mínimo 8 caracteres"));
    }

    @Test
    @Order(9)
    @DisplayName("Should throw an exception when user username is incorrect")
    void shouldThrowAnExceptionIWhenUserUsernameIsIncorrect() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user999@domain.com", "password");

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(401)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Usuário ou senha inválidos"));
    }

    @Test
    @Order(10)
    @DisplayName("Should throw an exception when user password is incorrect")
    void shouldThrowAnExceptionWhenUserPasswordIsIncorrect() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user@domain.com", "password999");

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(401)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Usuário ou senha inválidos"));
    }

    @Test
    @Order(6)
    @DisplayName("Should register an user when information are valid")
    void shouldRegisterAnUserWhenInformationAreValid() {
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName",
                "LastName",
                "1975-04-12",
                "user@domain.com",
                "password"
        );

        var result = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(201)
                .extract()
                .body()
                .as(UserInfoResponseDto.class);

        String fullName = userInfoRequestDto.firstName() + " " + userInfoRequestDto.lastName();
        assertNotNull(result);
        assertEquals(fullName, result.fullName());
        assertEquals(userInfoRequestDto.birthDate(), result.birthDate());
        assertEquals(userInfoRequestDto.username(), result.username());
        assertNotNull(result.roles());
        assertNotNull(result.createdAt());
        assertEquals(true, result.active());
    }

    @Test
    @Order(1)
    @DisplayName("Should throw an exception when user information are empty")
    void shouldThrowAnExceptionWhenUserInformationAreEmpty() {
        userInfoRequestDto = UserMocks.mockRequestDto(
                "",
                "",
                "",
                "",
                ""
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("O primeiro nome é obrigatório"));
        assertTrue(response.message().contains("O sobrenome é obrigatório"));
        assertTrue(response.message().contains("A data de nascimento é obrigatória"));
        assertTrue(response.message().contains("O utilizador deve ter pelo menos 18 anos"));
        assertTrue(response.message().contains("O nome de utilizador é obrigatório"));
        assertTrue(response.message().contains("O nome de utilizador deve ter entre 4 e 50 caracteres"));
        assertTrue(response.message().contains("A senha é obrigatória"));
        assertTrue(response.message().contains("A senha deve ter no mínimo 8 caracteres"));
    }

    @Test
    @Order(2)
    @DisplayName("Should throw an exception when user birth date is on future")
    void shouldThrowAnExceptionWhenUserBirthDateIsOnFuture() {
        LocalDate today = LocalDate.now();
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName",
                "LastName",
                today.plusDays(1L).toString(),
                "user2@domain.com",
                "password"
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed"));
        assertTrue(response.message().contains("A data de nascimento deve estar no passado"));
        assertTrue(response.message().contains("O utilizador deve ter pelo menos 18 anos"));
    }

    @Test
    @Order(3)
    @DisplayName("Should throw an exception when user has an invalid age")
    void shouldThrowAnExceptionWhenUserHasAnInvalidAge() {
        LocalDate today = LocalDate.now();
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName3",
                "LastName3",
                today.minusYears(151).toString(),
                "user3@domain.com",
                "password"
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed"));
        assertTrue(response.message().contains("A data de nascimento informada é inválida (limite de 150 anos)"));
    }

    @Test
    @Order(4)
    @DisplayName("Should throw an exception when user do not have legal age")
    void shouldThrowAnExceptionWhenUserDoNotHaveLegalAge() {
        LocalDate today = LocalDate.now();
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName3",
                "LastName3",
                today.minusYears(17).toString(),
                "user3@domain.com",
                "password"
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed"));
        assertTrue(response.message().contains("O utilizador deve ter pelo menos 18 anos"));
    }


    @Test
    @Order(7)
    @DisplayName("Should throw an exception when user email already exists")
    void shouldThrowAnExceptionWhenUserEmailAlreadyExists() {
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName2",
                "LastName2",
                "1991-07-24",
                "user@domain.com",
                "password2"
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(409)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Email já utilizado, por favor utilize um email válido"));
    }

    @Test
    @Order(5)
    @DisplayName("Should throw an exception when user password do not have eight characters")
    void shouldThrowAnExceptionWhenUserPasswordDoNotHaveEightCharacters() {
        userInfoRequestDto = UserMocks.mockRequestDto(
                "FirstName4",
                "LastName4",
                "2001-09-23",
                "user4@domain.com",
                "p4sswor"
        );

        var response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userInfoRequestDto)
                .when()
                .post("/register")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed"));
        assertTrue(response.message().contains("A senha deve ter no mínimo 8 caracteres"));
    }

    @Test
    @Order(12)
    @DisplayName("Should refresh token when user token is valid")
    void shouldRefreshTokenWhenUserTokenIsValid() throws InterruptedException {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user@domain.com", "password");

        var loginResult = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        String tokenWithBearer = "Bearer " + loginResult.token();

        Thread.sleep(1000);

        var refreshTokenResult = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, tokenWithBearer)
                .when()
                .post("/refresh")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        assertNotNull(refreshTokenResult);
        assertEquals(loginResult.id(), refreshTokenResult.id());
        assertEquals(loginResult.fullName(), refreshTokenResult.fullName());
        assertEquals(loginResult.username(), refreshTokenResult.username());
        assertEquals(loginResult.roles(), refreshTokenResult.roles());
        assertNotEquals(loginResult.token(), refreshTokenResult.token());
    }

    @Test
    @Order(13)
    @DisplayName("Should throw an exception when user token is invalid")
    void shouldThrowAnExceptionWhenUserTokenIsInvalid() {
        String token = UserMocks.generateRandomToken("test");
        String tokenWithBearer = "Bearer " + token;

        ExceptionResponse response = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, tokenWithBearer)
                .when()
                .post("/refresh")
                .then()
                .statusCode(401)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("Token inválido", response.message());
    }

    @Test
    @Order(15)
    @DisplayName("Should throw an exception when user not found")
    void shouldThrowAnExceptionWhenUserNotFound() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user@domain.com", "password");
        User user = userRepository.findByUsername(userCredentialsRequestDto.username()).get();
        user.setActive(true);
        user = userRepository.save(user);

        var loginResult = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        String tokenWithBearer = "Bearer " + loginResult.token();

        userRepository.delete(user);

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, tokenWithBearer)
                .when()
                .post("/refresh")
                .then()
                .statusCode(401);
    }

    @Test
    @Order(14)
    @DisplayName("Should throw an exception when user is deactivated")
    void shouldThrowAnExceptionWhenUserIsDeactivated() {
        userCredentialsRequestDto = UserMocks.mockRequestDto("user@domain.com", "password");

        var loginResult = given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .body(userCredentialsRequestDto)
                .when()
                .post("/login")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        String tokenWithBearer = "Bearer " + loginResult.token();

        User user = userRepository.findByUsername(userCredentialsRequestDto.username()).get();
        user.setActive(false);
        userRepository.save(user);

        given().spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, tokenWithBearer)
                .when()
                .post("/refresh")
                .then()
                .statusCode(401);
    }

}
