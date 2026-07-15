package com.jeanbatista.sentinel.integrationtests.swagger;

import com.jeanbatista.sentinel.configs.TestConfigs;
import com.jeanbatista.sentinel.integrationtests.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class SwaggerIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("Should display Swagger UI page")
    public void shouldDisplaySwaggerUiPage() {
        var content = given()
                .basePath("/swagger-ui/index.html")
                .port(TestConfigs.SERVER_PORT)
                .when()
                .get()
                .then()
                .statusCode(200)
                .extract()
                .body()
                .asString();

        assertTrue(content.contains("Swagger UI"));
    }

    @Test
    @DisplayName("Should return OpenAPI JSON documentation")
    public void shouldReturnOpenApiJson() {
        given()
                .basePath("/v3/api-docs")
                .port(TestConfigs.SERVER_PORT)
                .when()
                .get()
                .then()
                .statusCode(200)
                .contentType(TestConfigs.CONTENT_TYPE_JSON);
    }
}
