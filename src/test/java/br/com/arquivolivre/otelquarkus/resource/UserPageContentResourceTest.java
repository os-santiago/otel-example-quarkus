package br.com.arquivolivre.otelquarkus.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

import br.com.arquivolivre.otelquarkus.model.User;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class UserPageContentResourceTest {

    private List<Map<String, Object>> all;

    @BeforeEach
    void loadUsers() {
        all = fetchAll();
        int missing = 5 - all.size();
        for (int i = 0; i < missing; i++) {
            given().contentType(ContentType.JSON)
                    .body(new User("Page User", "page-" + UUID.randomUUID() + "@example.com", "b"))
                    .when()
                    .post("/api/users")
                    .then()
                    .statusCode(201);
        }
        all = fetchAll();
    }

    private static List<Map<String, Object>> fetchAll() {
        List<Map<String, Object>> list =
                given().when()
                        .get("/api/users")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getList("$");
        List<Map<String, Object>> sorted = new java.util.ArrayList<>(list);
        sorted.sort(Comparator.comparingLong(m -> ((Number) m.get("id")).longValue()));
        return sorted;
    }

    private JsonPath page(Integer page, Integer size) {
        var req = given();
        if (page != null) {
            req = req.queryParam("page", page);
        }
        if (size != null) {
            req = req.queryParam("size", size);
        }
        return req.when().get("/api/users/page").then().statusCode(200).extract().jsonPath();
    }

    private static int pages(int total, int size) {
        return (total + size - 1) / size;
    }

    @Test
    void allUsersListHasAtLeastFive() {
        assertThat(all.size(), greaterThanOrEqualTo(5));
    }

    @Test
    void firstPageHasFirstTwoIdsInOrderWithMetadata() {
        JsonPath body = page(0, 2);
        assertThat(body.getList("items"), equalTo(all.subList(0, 2)));
        assertThat(body.getInt("page"), equalTo(0));
        assertThat(body.getInt("size"), equalTo(2));
        assertThat(body.getLong("totalElements"), equalTo((long) all.size()));
        assertThat(body.getInt("totalPages"), equalTo(pages(all.size(), 2)));
    }

    @Test
    void lastPartialPageHasRemainingItems() {
        int size = 2;
        int lastPage = pages(all.size(), size) - 1;
        JsonPath body = page(lastPage, size);
        assertThat(body.getList("items"), equalTo(all.subList(lastPage * size, all.size())));
        assertThat(body.getInt("page"), equalTo(lastPage));
        assertThat(body.getInt("totalPages"), equalTo(lastPage + 1));
    }

    @Test
    void pagesConcatenateToFullOrderedList() {
        List<Object> collected = new java.util.ArrayList<>();
        int totalPages = pages(all.size(), 2);
        for (int p = 0; p < totalPages; p++) {
            collected.addAll(page(p, 2).getList("items"));
        }
        assertThat(collected, equalTo((List<Object>) (List<?>) all));
    }

    @Test
    void pastLastPageIsEmptyWithTotal() {
        int size = 2;
        JsonPath body = page(pages(all.size(), size), size);
        assertThat(body.getList("items"), empty());
        assertThat(body.getLong("totalElements"), equalTo((long) all.size()));
    }

    @Test
    void hugePageIsEmptyWithTotal() {
        JsonPath body = page(1073741824, 4);
        assertThat(body.getList("items"), empty());
        assertThat(body.getLong("totalElements"), equalTo((long) all.size()));
    }

    @Test
    void defaultsReturnAllWhenWithinTwenty() {
        JsonPath body = page(null, null);
        assertThat(body.getInt("page"), equalTo(0));
        assertThat(body.getInt("size"), equalTo(20));
        assertThat(body.getInt("totalPages"), equalTo(pages(all.size(), 20)));
        assertThat(body.getList("items"), equalTo(all.subList(0, Math.min(20, all.size()))));
    }
}
