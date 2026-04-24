package com.jeanbatista.sentinel.integrationtests.actuator;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.oneOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class ActuatorIntegrationTest extends AbstractIntegrationTest {

    private static RequestSpecification specification;

    @BeforeEach
    void setup() {
        specification = new RequestSpecBuilder()
                .setBasePath(TestConfigs.ACTUATOR_BASE_PATH)
                .setPort(TestConfigs.SERVER_PORT)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();
    }

    @Test
    @DisplayName("Should allow public access to health")
    void shouldAllowPublicAccessToHealth() {

        String content = given()
                .spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/health")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertTrue(content.contains("components"));
        assertTrue(content.contains("groups"));
        assertTrue(content.contains("status"));
    }

    @Test
    @DisplayName("Should allow public access to info")
    void shouldAllowPublicAccessToInfo() {

        String content = given()
                .spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/info")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertTrue(content.contains("java")); // Informacoes sobre o Java
        assertTrue(content.contains("os")); // Informacoes sobre o Sistema Operacional
    }

    @Test
    @DisplayName("Should deny access to metrics for unauthenticated users")
    void shouldDenyAccessToMetricsForUnauthenticated() {
        given()
                .spec(specification)
                .contentType(TestConfigs.CONTENT_TYPE_JSON)
                .when()
                .get("/metrics")
                .then()
                .statusCode(is(oneOf(HttpStatus.UNAUTHORIZED.value(), HttpStatus.FORBIDDEN.value())));
    }

}
