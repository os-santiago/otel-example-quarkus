package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;

import br.com.arquivolivre.otelquarkus.model.User;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Data-level tests. Expectations are derived from GET /api/users (sorted by id), after making sure
 * at least 5 users exist, so they do not depend on what other tests leave behind.
 */
@QuarkusTest
class UserResourcePageDataTest {

    private static List<Integer> sortedIds() {
        List<Integer> ids =
                new ArrayList<>(
                        given().when().get("/api/users").jsonPath().getList("id", Integer.class));
        Collections.sort(ids);
        return ids;
    }

    private static List<Integer> ensureFiveUsers() {
        List<Integer> ids = sortedIds();
        while (ids.size() < 5) {
            User user =
                    new User("Page User", "paging-" + UUID.randomUUID() + "@example.com", "bio");
            given().contentType(ContentType.JSON)
                    .body(user)
                    .when()
                    .post("/api/users")
                    .then()
                    .statusCode(201);
            ids = sortedIds();
        }
        return ids;
    }

    private static void checkPage(int page, int size) {
        List<Integer> ids = ensureFiveUsers();
        int n = ids.size();
        int from = (int) Math.min((long) page * size, n);
        List<Integer> expected = ids.subList(from, Math.min(from + size, n));
        given().queryParam("page", page)
                .queryParam("size", size)
                .when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items.id", equalTo(expected))
                .body("page", equalTo(page))
                .body("size", equalTo(size))
                .body("totalElements", equalTo(n))
                .body("totalPages", equalTo((n + size - 1) / size));
    }

    @Test
    void allUsersStillListed() {
        List<Integer> ids = ensureFiveUsers();
        given().when()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("$", hasSize(ids.size()))
                .body("$", hasSize(greaterThanOrEqualTo(5)));
    }

    @Test
    void firstPage() {
        checkPage(0, 2);
    }

    @Test
    void thirdPage() {
        checkPage(2, 2);
    }

    @Test
    void pastLastPageIsEmpty() {
        int n = ensureFiveUsers().size();
        checkPage((n + 1) / 2 + 1, 2);
    }

    @Test
    void defaultsReturnFirstPageOfTwenty() {
        List<Integer> ids = ensureFiveUsers();
        int n = ids.size();
        given().when()
                .get("/api/users/page")
                .then()
                .statusCode(200)
                .body("items.id", equalTo(ids.subList(0, Math.min(20, n))))
                .body("page", equalTo(0))
                .body("size", equalTo(20))
                .body("totalElements", equalTo(n))
                .body("totalPages", equalTo((n + 19) / 20));
    }
}
