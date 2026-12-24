package org.acme;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
@TestProfile(SampleMoviesTest.Demo.class)
class SampleMoviesTest {

    public static class Demo implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("filmregal.sample-movies", "true");
        }
    }

    @Test
    void sampleMoviesAppearOnlyOnFirstVisit() {
        String visitor = UUID.randomUUID().toString();

        List<String> ids = given().cookie(VisitorCookie.NAME, visitor)
                .get("/movies")
                .then().statusCode(200).body("size()", is(6))
                .extract().path("id");
        ids.forEach(id -> given().cookie(VisitorCookie.NAME, visitor).delete("/movies/" + id)
                .then().statusCode(204));

        given().cookie(VisitorCookie.NAME, visitor).get("/movies").then().body("size()", is(0));
    }
}
