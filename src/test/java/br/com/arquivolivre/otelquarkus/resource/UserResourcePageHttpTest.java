package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserResourcePageHttpTest {

    @Test
    void negativePageIs400() {
        given().queryParam("page", -1).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void zeroSizeIs400() {
        given().queryParam("size", 0).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void oversizedIs400() {
        given().queryParam("size", 101).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void defaultsAreApplied() {
        given().when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(20));
    }
}
