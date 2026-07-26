package com.jeanbatista.sentinel.integrationtests.controllers;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.request.UserPasswordUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserProfileUpdateRequestDto;
import com.jeanbatista.sentinel.dto.request.UserUsernameUpdateRequestDto;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.dto.response.UserInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.response.ExceptionResponse;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.mocks.UserMocks;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserControllerTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;
    private static String username = "user@domain.com";
    private static String password = "password";
    private static String newPassword = "newPassword";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setup() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        userRepository.deleteAll();
        String userToken = createTestUserAndGetToken(username, password, UserRole.ROLE_USER);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.USER_CONTROLLER_BASE_PATH)
                .setPort(TestConfigs.SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .addHeader(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();
    }

    @Test
    @Order(1)
    @DisplayName("Should get user profile successfully when the user is authenticated")
    public void shouldGetUserProfileSuccessfully() {
        var result = given().spec(specification)
                .when()
                .get("/me")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserInfoResponseDto.class);

        assertNotNull(result);
        assertEquals("Test USER", result.fullName());
        assertEquals(username, result.username());
    }

    @Test
    @Order(2)
    @DisplayName("Should return forbidden getting the user profile when user is not authenticated")
    public void shouldReturnForbiddenWhenGettingUserProfileWithoutAuth() {
        RequestSpecification specWithoutAuth = new RequestSpecBuilder()
                .setBasePath("/api/v1/users")
                .setPort(TestConfigs.SERVER_PORT)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();

        given().spec(specWithoutAuth)
                .when()
                .get("/me")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(3)
    @DisplayName("Should update user profile successfully when user is authenticated")
    public void shouldUpdateUserProfileSuccessfully() {
        UserProfileUpdateRequestDto profileUpdateDto = UserMocks.mockRequestDto("John", "Doe", "1990-05-20");

        var result = given().spec(specification)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserInfoResponseDto.class);

        assertNotNull(result);
        assertEquals("John Doe", result.fullName());
        assertEquals("1990-05-20", result.birthDate().toString());
    }

    @Test
    @Order(4)
    @DisplayName("Should return forbidden updating user profile when user is not authenticated")
    public void shouldReturnForbiddenWhenUpdatingProfileWithoutAuth() {
        RequestSpecification specWithoutAuth = new RequestSpecBuilder()
                .setBasePath("/api/v1/users")
                .setPort(TestConfigs.SERVER_PORT)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();

        UserProfileUpdateRequestDto profileUpdateDto = UserMocks.mockRequestDto("John", "Doe", "1990-05-20");

        given().spec(specWithoutAuth)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(5)
    @DisplayName("Should thrown an exception updating user profile when first name is empty")
    public void shouldThrowExceptionWhenUpdatingProfileWithEmptyFirstName() {
        UserProfileUpdateRequestDto profileUpdateDto = UserMocks.mockRequestDto("", "Doe", "1990-05-20");

        var response = given().spec(specification)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("O primeiro nome é obrigatório"));
    }

    @Test
    @Order(6)
    @DisplayName("Should thrown an exception updating user profile when last name is empty")
    public void shouldThrowExceptionWhenUpdatingProfileWithEmptyLastName() {
        UserProfileUpdateRequestDto profileUpdateDto = UserMocks.mockRequestDto("John", "", "1990-05-20");

        var response = given().spec(specification)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("O sobrenome é obrigatório"));
    }

    @Test
    @Order(7)
    @DisplayName("Should thrown an exception updating user profile when birth date is empty")
    public void shouldThrowExceptionWhenUpdatingProfileWithEmptyBirthDate() {
        UserProfileUpdateRequestDto profileUpdateDto = UserMocks.mockRequestDto("John", "Doe", "");

        var response = given().spec(specification)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("A data de nascimento é obrigatória"));
    }

    @Test
    @Order(8)
    @DisplayName("Should thrown an exception updating user profile when birth date is invalid")
    public void shouldThrowExceptionWhenUpdatingProfileWithInvalidBirthDate() {
        UserProfileUpdateRequestDto profileUpdateDto = new UserProfileUpdateRequestDto("John", "Doe", null);

        var response = given().spec(specification)
                .body(profileUpdateDto)
                .when()
                .put("/me")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("A data de nascimento é obrigatória"));
    }

    @Test
    @Order(9)
    @DisplayName("Should update user password successfully when user is authenticated")
    public void shouldUpdateUserPasswordSuccessfully() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto(password, newPassword);

        given().spec(specification)
                .body(passwordDto)
                .when()
                .patch("/me/password")
                .then()
                .statusCode(204);
    }

    @Test
    @Order(10)
    @DisplayName("Should return forbidden updating user password when user is not authenticated")
    public void shouldReturnForbiddenWhenUpdatingPasswordWithoutAuth() {
        RequestSpecification specWithoutAuth = new RequestSpecBuilder()
                .setBasePath("/api/v1/users")
                .setPort(TestConfigs.SERVER_PORT)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();

        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto(password, newPassword);

        given().spec(specWithoutAuth)
                .body(passwordDto)
                .when()
                .patch("/me/password")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(11)
    @DisplayName("Should throw an exception updating the user password when the new password is empty")
    public void shouldThrowExceptionWhenUpdatingPasswordWithEmptyNewPassword() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto(password, "");

        var response = given().spec(specification)
                .body(passwordDto)
                .when()
                .patch("/me/password")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("A nova senha é obrigatória"));
    }

    @Test
    @Order(12)
    @DisplayName("Should throw an exception updating the user password when the new password is the same as the old password")
    public void shouldThrowExceptionWhenUpdatingPasswordWithSamePassword() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto(newPassword, newPassword);

        String newToken = createTestUserAndGetToken(username, newPassword, UserRole.ROLE_USER);
        specification.header(TestConfigs.HEADER_PARAM_AUTHORIZATION, newToken);

        var response = given().spec(specification)
                .body(passwordDto)
                .when()
                .patch("/me/password")
                .then()
                .statusCode(422)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("A nova senha não pode ser igual à senha atual", response.message());
    }

    @Test
    @Order(13)
    @DisplayName("Should throw an exception updating the user password when the old password is incorrect")
    public void shouldThrowExceptionWhenUpdatingPasswordWithIncorrectOldPassword() {
        UserPasswordUpdateRequestDto passwordDto = new UserPasswordUpdateRequestDto("wrongPassword", "anotherNewPassword");

        var response = given().spec(specification)
                .body(passwordDto)
                .when()
                .patch("/me/password")
                .then()
                .statusCode(422)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("A senha atual está incorreta", response.message());
    }

    @Test
    @Order(14)
    @DisplayName("Should update user username successfully when user is authenticated")
    public void shouldUpdateUserUsernameSuccessfully() {
        String newUsername = "new.user@domain.com";
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto(newUsername);

        var result = given().spec(specification)
                .body(usernameDto)
                .when()
                .patch("/me/email")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .as(UserAuthInfoResponseDto.class);

        assertNotNull(result.token());

        username = newUsername;
        specification.header(TestConfigs.HEADER_PARAM_AUTHORIZATION, "Bearer " + result.token());
    }

    @Test
    @Order(15)
    @DisplayName("Should return forbidden updating user username when user is not authenticated")
    public void shouldReturnForbiddenWhenUpdatingUsernameWithoutAuth() {
        RequestSpecification specWithoutAuth = new RequestSpecBuilder()
                .setBasePath("/api/v1/users")
                .setPort(TestConfigs.SERVER_PORT)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();

        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("another.new.user@domain.com");

        given().spec(specWithoutAuth)
                .body(usernameDto)
                .when()
                .patch("/me/email")
                .then()
                .statusCode(403);
    }

    @Test
    @Order(16)
    @DisplayName("Should throw an exception updating the user username when the new username is empty")
    public void shouldThrowExceptionWhenUpdatingUsernameWithEmptyUsername() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("");

        var response = given().spec(specification)
                .body(usernameDto)
                .when()
                .patch("/me/email")
                .then()
                .statusCode(400)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertTrue(response.message().contains("Validation Failed:"));
        assertTrue(response.message().contains("O e-mail é obrigatório"));
    }

    @Test
    @Order(17)
    @DisplayName("Should throw an exception updating the user username when the new username is the same as the old username")
    public void shouldThrowExceptionWhenUpdatingUsernameWithSameUsername() {
        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto(username);

        var response = given().spec(specification)
                .body(usernameDto)
                .when()
                .patch("/me/email")
                .then()
                .statusCode(422)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("Não é possível alterar para o mesmo email", response.message());
    }

    @Test
    @Order(18)
    @DisplayName("Should throw an exception updating the user username when the new username already exists")
    public void shouldThrowExceptionWhenUpdatingUsernameWithExistingUsername() {
        createTestUserAndGetToken("existing.email@test.com", "password", UserRole.ROLE_USER);

        UserUsernameUpdateRequestDto usernameDto = new UserUsernameUpdateRequestDto("existing.email@test.com");

        var response = given().spec(specification)
                .body(usernameDto)
                .when()
                .patch("/me/email")
                .then()
                .statusCode(409)
                .extract()
                .body()
                .as(ExceptionResponse.class);

        assertEquals("Email já utilizado, por favor utilize um email válido", response.message());
    }

    private String createTestUserAndGetToken(String username, String password, UserRole role) {
        userRepository.findByUsername(username).ifPresent(userRepository::delete);

        User user = User.builder()
                .firstName("Test")
                .lastName(role.name().replace("ROLE_", ""))
                .username(username)
                .password(passwordEncoder.encode(password))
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