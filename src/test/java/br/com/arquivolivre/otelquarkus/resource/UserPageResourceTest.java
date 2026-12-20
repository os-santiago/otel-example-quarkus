package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserPageResourceTest {

    @Test
    void firstPage() {
        given().queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items.size()", lessThanOrEqualTo(2))
                .body("page", equalTo(0))
                .body("size", equalTo(2));
    }

    @Test
    void pastLastPageIsEmpty() {
        given().queryParam("page", 1000)
                .queryParam("size", 2)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", empty());
    }

    @Test
    void hugePageDoesNotWrapAround() {
        given().queryParam("page", 1073741824)
                .queryParam("size", 4)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", empty());
    }

    @Test
    void defaultsApply() {
        given().when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(20));
    }

    @Test
    void invalidParamsReturn400() {
        given().queryParam("page", -1).when().get("/api/users/page").then().statusCode(400);
        given().queryParam("size", 0).when().get("/api/users/page").then().statusCode(400);
        given().queryParam("size", 101).when().get("/api/users/page").then().statusCode(400);
    }
}
