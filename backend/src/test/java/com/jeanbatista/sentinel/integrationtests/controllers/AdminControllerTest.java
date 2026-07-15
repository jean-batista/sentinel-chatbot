package com.jeanbatista.sentinel.integrationtests.controllers;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.domain.enums.UserRole;
import com.jeanbatista.sentinel.domain.model.User;
import com.jeanbatista.sentinel.domain.repositories.UserRepository;
import com.jeanbatista.sentinel.dto.response.UserAuthInfoResponseDto;
import com.jeanbatista.sentinel.exceptions.ExceptionResponse;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import com.jeanbatista.sentinel.security.JwtTokenProvider;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AdminControllerTest extends AbstractIntegrationTest {

    private RequestSpecification specification;
    private String superAdminToken;
    private String adminToken;
    private String userToken;
    private User targetUser;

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

        userRepository.deleteAllInBatch();

        superAdminToken = createTestUserAndGetToken("superadmin@test.com", "password", UserRole.ROLE_SUPER_ADMIN);
        adminToken = createTestUserAndGetToken("admin@test.com", "password", UserRole.ROLE_ADMIN);
        userToken = createTestUserAndGetToken("user@test.com", "password", UserRole.ROLE_USER);

        targetUser = User.builder()
                .firstName("Target").lastName("User")
                .username("target@test.com")
                .password(passwordEncoder.encode("password"))
                .birthDate(LocalDate.now().minusYears(25)).active(true)
                .roles(new HashSet<>(Set.of(UserRole.ROLE_USER)))
                .build();
        targetUser = userRepository.save(targetUser);

        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.ADMIN_CONTROLLER_BASE_PATH)
                .setPort(TestConfigs.SERVER_PORT)
                .setContentType(TestConfigs.CONTENT_TYPE_JSON)
                .build();
    }

    @Test
    @Order(1)
    @DisplayName("Should find all users when user is super admin")
    void shouldFindAllUsersWhenUserIsSuperAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .when().get("/users")
                .then().statusCode(200);
    }

    @Test
    @Order(2)
    @DisplayName("Should find all users when user is admin")
    void shouldFindAllUsersWhenUserIsAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .when().get("/users")
                .then().statusCode(200);
    }

    @Test
    @Order(3)
    @DisplayName("Should return forbidden when finding all users and user is user")
    void shouldReturnForbiddenWhenFindingAllUsersAndUserIsUser() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .when().get("/users")
                .then().statusCode(403);
    }

    @Test
    @Order(4)
    @DisplayName("Should find user by id when user is admin")
    void shouldFindUserByIdWhenUserIsAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("id", targetUser.getId())
                .when().get("/users/{id}")
                .then().statusCode(200);
    }

    @Test
    @Order(5)
    @DisplayName("Should return forbidden when finding user by id and user is user")
    void shouldReturnForbiddenWhenFindingUserByIdAndUserIsUser() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .pathParam("id", targetUser.getId())
                .when().get("/users/{id}")
                .then().statusCode(403);
    }

    @Test
    @Order(6)
    @DisplayName("Should return not found when finding user by a non-existent id")
    void shouldReturnNotFoundWhenFindingUserByNonExistentId() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("id", UUID.randomUUID())
                .when().get("/users/{id}")
                .then().statusCode(404);
    }

    @Test
    @Order(7)
    @DisplayName("Should find user by username when user is admin")
    void shouldFindUserByUsernameWhenUserIsAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("username", targetUser.getUsername())
                .when().get("/users/username/{username}")
                .then().statusCode(200);
    }

    @Test
    @Order(8)
    @DisplayName("Should return forbidden when finding user by username and user is user")
    void shouldReturnForbiddenWhenFindingUserByUsernameAndUserIsUser() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .pathParam("username", targetUser.getUsername())
                .when().get("/users/username/{username}")
                .then().statusCode(403);
    }

    @Test
    @Order(9)
    @DisplayName("Should return not found when finding user by a non-existent username")
    void shouldReturnNotFoundWhenFindingUserByNonExistentUsername() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("username", "nonexistent@test.com")
                .when().get("/users/username/{username}")
                .then().statusCode(404);
    }

    @Test
    @Order(10)
    @DisplayName("Should promote user when user is super admin")
    void shouldPromoteUserWhenUserIsSuperAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/promote")
                .then().statusCode(204);

        User promotedUser = userRepository.findById(targetUser.getId()).get();
        assertTrue(promotedUser.getRoles().contains(UserRole.ROLE_ADMIN));
    }

    @Test
    @Order(11)
    @DisplayName("Should return forbidden when promoting user and user is admin")
    void shouldReturnForbiddenWhenPromotingUserAndUserIsAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/promote")
                .then().statusCode(403);
    }

    @Test
    @Order(12)
    @DisplayName("Should return forbidden when promoting user and user is user")
    void shouldReturnForbiddenWhenPromotingUserAndUserIsUser() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, userToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/promote")
                .then().statusCode(403);
    }

    @Test
    @Order(13)
    @DisplayName("Should return not found when promoting a non-existent user")
    void shouldReturnNotFoundWhenPromotingNonExistentUser() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", UUID.randomUUID())
                .when().patch("/users/{id}/promote")
                .then().statusCode(404);
    }

    @Test
    @Order(14)
    @DisplayName("Should throw exception when promoting an inactive user")
    void shouldThrowExceptionWhenPromotingInactiveUser() {
        targetUser.setActive(false);
        userRepository.save(targetUser);

        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/promote")
                .then().statusCode(422)
                .extract().body().as(ExceptionResponse.class);

        assertEquals("Não é possível promover um usuário inativo", response.message());
    }

    @Test
    @Order(15)
    @DisplayName("Should throw exception when promoting a user who is already super admin")
    void shouldThrowExceptionWhenPromotingUserWhoIsAlreadySuperAdmin() {
        User superAdminUser = userRepository.findByUsername("superadmin@test.com").get();

        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", superAdminUser.getId())
                .when().patch("/users/{id}/promote")
                .then().statusCode(400)
                .extract().body().as(ExceptionResponse.class);

        assertEquals("Este usuário já possui o nível mais alto de acesso e não pode ser promovido", response.message());
    }

    @Test
    @Order(16)
    @DisplayName("Should demote user when user is super admin")
    void shouldDemoteUserWhenUserIsSuperAdmin() {
        targetUser.getRoles().add(UserRole.ROLE_ADMIN);
        userRepository.save(targetUser);

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/demote")
                .then().statusCode(204);

        User demotedUser = userRepository.findById(targetUser.getId()).get();
        assertFalse(demotedUser.getRoles().contains(UserRole.ROLE_ADMIN));
    }

    @Test
    @Order(17)
    @DisplayName("Should return forbidden when demoting user and user is admin")
    void shouldReturnForbiddenWhenDemotingUserAndUserIsAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, adminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/demote")
                .then().statusCode(403);
    }

    @Test
    @Order(18)
    @DisplayName("Should throw exception when demoting a user without admin role")
    void shouldThrowExceptionWhenDemotingUserWithoutAdminRole() {
        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/demote")
                .then().statusCode(400)
                .extract().body().as(ExceptionResponse.class);

        assertEquals("Este usuário já possui o nível mais baixo de acesso e não pode ser rebaixado", response.message());
    }

    @Test
    @Order(19)
    @DisplayName("Should deactivate user when user is super admin")
    void shouldDeactivateUserWhenUserIsSuperAdmin() {
        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().delete("/users/{id}/deactivate")
                .then().statusCode(204);

        User deactivatedUser = userRepository.findById(targetUser.getId()).get();
        assertFalse(deactivatedUser.getActive());
    }

    @Test
    @Order(20)
    @DisplayName("Should throw exception when deactivating an already inactive user")
    void shouldThrowExceptionWhenDeactivatingAlreadyInactiveUser() {
        targetUser.setActive(false);
        userRepository.save(targetUser);

        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().delete("/users/{id}/deactivate")
                .then().statusCode(422)
                .extract().body().as(ExceptionResponse.class);

        assertEquals("Usuário já desativado", response.message());
    }

    @Test
    @Order(21)
    @DisplayName("Should reactivate user when user is super admin")
    void shouldReactivateUserWhenUserIsSuperAdmin() {
        targetUser.setActive(false);
        userRepository.save(targetUser);

        given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/reactivate")
                .then().statusCode(204);

        User reactivatedUser = userRepository.findById(targetUser.getId()).get();
        assertTrue(reactivatedUser.getActive());
    }

    @Test
    @Order(22)
    @DisplayName("Should throw exception when reactivating an already active user")
    void shouldThrowExceptionWhenReactivatingAlreadyActiveUser() {
        var response = given().spec(specification)
                .header(TestConfigs.HEADER_PARAM_AUTHORIZATION, superAdminToken)
                .pathParam("id", targetUser.getId())
                .when().patch("/users/{id}/reactivate")
                .then().statusCode(422)
                .extract().body().as(ExceptionResponse.class);

        assertEquals("Usuário já ativo", response.message());
    }

    private String createTestUserAndGetToken(String username, String password, UserRole role) {
        Set<UserRole> roles = new HashSet<>();
        roles.add(UserRole.ROLE_USER);
        if (role == UserRole.ROLE_ADMIN || role == UserRole.ROLE_SUPER_ADMIN) {
            roles.add(UserRole.ROLE_ADMIN);
        }
        if (role == UserRole.ROLE_SUPER_ADMIN) {
            roles.add(UserRole.ROLE_SUPER_ADMIN);
        }

        User user = User.builder()
                .firstName("Test").lastName(role.name().replace("ROLE_", ""))
                .username(username).password(passwordEncoder.encode(password))
                .birthDate(LocalDate.now().minusYears(20)).active(true)
                .roles(roles)
                .build();
        user = userRepository.save(user);

        UserAuthInfoResponseDto authDto = jwtTokenProvider.createToken(
                user.getId(), user.getFirstName() + " " + user.getLastName(),
                user.getUsername(), user.getRoles()
        );

        return "Bearer " + authDto.token();
    }
}