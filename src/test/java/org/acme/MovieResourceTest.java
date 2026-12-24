package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;
import java.util.stream.IntStream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class MovieResourceTest {

    private static final String ALICE = UUID.randomUUID().toString();
    private static final String BOB = UUID.randomUUID().toString();

    @Inject
    MovieRepository movies;

    @BeforeEach
    void cleanDatabase() {
        movies.deleteAll();
    }

    @Test
    void createsMovie() {
        as(ALICE).body(json("Inception", "Sci-Fi", 148))
                .post("/movies")
                .then()
                .statusCode(201)
                .body("id", notNullValue(),
                        "title", is("Inception"),
                        "category", is("Sci-Fi"),
                        "duration", is(148));
    }

    @Test
    void listsOwnMovies() {
        createMovie(ALICE, "Inception", "Sci-Fi", 148);
        createMovie(ALICE, "Titanic", "Romance", 195);

        as(ALICE).get("/movies").then().statusCode(200).body("size()", is(2));
    }

    @Test
    void getsMovieById() {
        String id = createMovie(ALICE, "Inception", "Sci-Fi", 148);

        as(ALICE).get("/movies/" + id).then().statusCode(200).body("title", is("Inception"));
    }

    @Test
    void unknownIdIsNotFound() {
        String id = new ObjectId().toString();

        as(ALICE).get("/movies/" + id).then().statusCode(404);
        as(ALICE).body(json("Updated", "Drama", 100)).put("/movies/" + id).then().statusCode(404);
        as(ALICE).delete("/movies/" + id).then().statusCode(404);
    }

    @Test
    void invalidIdIsBadRequest() {
        as(ALICE).get("/movies/not-a-valid-id").then().statusCode(400);
    }

    @Test
    void filtersByTitleAndCategory() {
        createMovie(ALICE, "Inception", "Sci-Fi", 148);
        createMovie(ALICE, "Matrix", "Sci-Fi", 136);
        createMovie(ALICE, "Titanic", "Romance", 195);

        as(ALICE).get("/movies/title/Inception").then().statusCode(200)
                .body("size()", is(1), "[0].title", is("Inception"));
        as(ALICE).get("/movies/category/Sci-Fi").then().statusCode(200).body("size()", is(2));
    }

    @Test
    void updatesMovie() {
        String id = createMovie(ALICE, "Inception", "Sci-Fi", 148);

        as(ALICE).body(json("Inception Updated", "Thriller", 150))
                .put("/movies/" + id)
                .then()
                .statusCode(200)
                .body("title", is("Inception Updated"),
                        "category", is("Thriller"),
                        "duration", is(150));
        as(ALICE).get("/movies/" + id).then().body("title", is("Inception Updated"));
    }

    @Test
    void deletesMovie() {
        String id = createMovie(ALICE, "Inception", "Sci-Fi", 148);

        as(ALICE).delete("/movies/" + id).then().statusCode(204);
        as(ALICE).get("/movies").then().statusCode(200).body("size()", is(0));
    }

    @Test
    void visitorsCannotSeeOrChangeEachOthersMovies() {
        String id = createMovie(ALICE, "Inception", "Sci-Fi", 148);

        as(BOB).get("/movies").then().body("size()", is(0));
        as(BOB).get("/movies/title/Inception").then().body("size()", is(0));
        as(BOB).get("/movies/category/Sci-Fi").then().body("size()", is(0));
        as(BOB).get("/movies/" + id).then().statusCode(404);
        as(BOB).body(json("Hacked", "Drama", 1)).put("/movies/" + id).then().statusCode(404);
        as(BOB).delete("/movies/" + id).then().statusCode(404);

        as(ALICE).get("/movies/" + id).then().statusCode(200).body("title", is("Inception"));
    }

    @Test
    void newVisitorGetsProtectedCookie() {
        given().header("X-Forwarded-Proto", "https")
                .get("/movies")
                .then()
                .statusCode(200)
                .header("Set-Cookie", allOf(startsWith("visitor="), containsStringIgnoringCase("HttpOnly"),
                        containsString("Secure"), containsString("SameSite=Lax")));
    }

    @Test
    void visitorIdIsNeverReturned() {
        createMovie(ALICE, "Inception", "Sci-Fi", 148);

        as(ALICE).get("/movies").then().body("[0]", not(hasKey("visitor")));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "{}",
            "{\"title\":\" \",\"category\":\"Drama\",\"duration\":90}",
            "{\"title\":\"Film\",\"category\":\"\",\"duration\":90}",
            "{\"title\":\"Film\",\"category\":\"Drama\",\"duration\":0}",
            "{\"title\":\"Film\",\"category\":\"Drama\",\"duration\":1001}"})
    void rejectsInvalidMovies(String body) {
        as(ALICE).body(body).post("/movies").then().statusCode(400);
    }

    @Test
    void rejectsTooLongTitle() {
        as(ALICE).body(json("x".repeat(101), "Drama", 90)).post("/movies").then().statusCode(400);
    }

    @Test
    void limitsMoviesPerVisitor() {
        movies.persist(IntStream.range(0, MovieResource.MAX_MOVIES_PER_VISITOR)
                .mapToObj(i -> new Movie(ALICE, "Film " + i, "Drama", 90)));

        as(ALICE).body(json("Zu viel", "Drama", 90)).post("/movies").then().statusCode(409);
        as(BOB).body(json("Passt noch", "Drama", 90)).post("/movies").then().statusCode(201);
    }

    private static RequestSpecification as(String visitor) {
        return given().cookie(VisitorCookie.NAME, visitor).contentType(ContentType.JSON);
    }

    private static String createMovie(String visitor, String title, String category, int duration) {
        return as(visitor).body(json(title, category, duration))
                .post("/movies")
                .then().statusCode(201)
                .extract().path("id");
    }

    private static String json(String title, String category, int duration) {
        return "{\"title\":\"%s\",\"category\":\"%s\",\"duration\":%d}".formatted(title, category, duration);
    }
}
