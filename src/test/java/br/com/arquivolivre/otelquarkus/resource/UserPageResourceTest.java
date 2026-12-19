package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserPageResourceTest {

    @Test
    void negativePageIsBadRequest() {
        given().queryParam("page", -1).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void zeroSizeIsBadRequest() {
        given().queryParam("size", 0).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void tooLargeSizeIsBadRequest() {
        given().queryParam("size", 101).when().get("/api/users/page").then().statusCode(400);
    }

    @Test
    void hugePageReturnsEmptyItems() {
        given().queryParam("page", 1073741824)
                .queryParam("size", 4)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", empty())
                .body("page", equalTo(1073741824))
                .body("size", equalTo(4));
    }

    @Test
    void defaultsApplied() {
        given().when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(20));
    }
}
