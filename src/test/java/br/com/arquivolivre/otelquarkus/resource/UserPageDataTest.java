package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import br.com.arquivolivre.otelquarkus.model.User;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserPageDataTest {

    private List<Integer> ids;

    /** Reset the table to exactly 5 known users, whatever other tests left behind. */
    @BeforeEach
    void resetToFiveUsers() {
        List<Integer> existing = given().when().get("/api/users").then().extract().path("id");
        for (Integer id : existing) {
            given().pathParam("id", id).when().delete("/api/users/{id}").then().statusCode(204);
        }
        ids = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            User user = new User("Page User " + i, "page" + i + "@example.com", "Bio " + i);
            Integer id =
                    given().contentType(ContentType.JSON)
                            .body(user)
                            .when()
                            .post("/api/users")
                            .then()
                            .statusCode(201)
                            .extract()
                            .path("id");
            ids.add(id);
        }
    }

    @Test
    void firstPage() {
        given().queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items.id", contains(ids.get(0), ids.get(1)))
                .body("items[0].name", equalTo("Page User 1"))
                .body("items[0].email", equalTo("page1@example.com"))
                .body("items[0].createdAt", notNullValue())
                .body("page", equalTo(0))
                .body("size", equalTo(2))
                .body("totalElements", equalTo(5))
                .body("totalPages", equalTo(3));
    }

    @Test
    void lastPage() {
        given().queryParam("page", 2)
                .queryParam("size", 2)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", hasSize(1))
                .body("items[0].id", equalTo(ids.get(4)))
                .body("page", equalTo(2))
                .body("totalPages", equalTo(3));
    }

    @Test
    void pastLastPage() {
        given().queryParam("page", 3)
                .queryParam("size", 2)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", empty())
                .body("totalElements", equalTo(5));
    }

    @Test
    void defaultsReturnAllUsers() {
        given().when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items.id", contains(ids.toArray()))
                .body("page", equalTo(0))
                .body("size", equalTo(20))
                .body("totalElements", equalTo(5))
                .body("totalPages", equalTo(1));
    }

    @Test
    void hugePageDoesNotWrapAround() {
        given().queryParam("page", 1073741824)
                .queryParam("size", 4)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items", empty())
                .body("totalElements", equalTo(5));
    }

    @Test
    void listAllUnchanged() {
        given().when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("$", hasSize(5))
                .body("id", contains(ids.toArray()));
    }
}
