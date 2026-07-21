package com.travelportfolio.qa.tests.api;

import com.travelportfolio.qa.config.ConfigReader;
import com.travelportfolio.qa.listeners.TestLifecycleExtension;
import com.travelportfolio.qa.model.api.PokemonResponse;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * API-layer testing (REST Assured) against PokeAPI -- a free, public,
 * stable REST API with no auth required. Demonstrates the bootcamp's API
 * module: status code checks, JSON body assertions, and response-to-POJO
 * deserialization, independent of the UI/DB layers.
 *
 * Doesn't extend BaseTest since there's no browser involved here -- just
 * @ExtendWith the same reporting extension so results land in the same
 * Extent report as everything else.
 */
@DisplayName("PokeAPI - GET /pokemon/{name}")
@ExtendWith(TestLifecycleExtension.class)
class PokemonApiTest {

    @BeforeAll
    static void setBaseUri() {
        RestAssured.baseURI = ConfigReader.get("api.pokeapi.baseUrl");
    }

    @Test
    @DisplayName("Known pokemon returns 200 with expected fields")
    void getKnownPokemonReturnsExpectedFields() {
        Response response = given()
                .pathParam("name", "ditto")
                .when()
                .get("/pokemon/{name}")
                .then()
                .statusCode(200)
                .body("name", equalTo("ditto"))
                .body("height", greaterThan(0))
                .body("weight", greaterThan(0))
                .extract().response();

        // Also verify via POJO deserialization, not just JsonPath assertions --
        // demonstrates mapping a real response body onto a Java object.
        PokemonResponse pokemon = response.as(PokemonResponse.class);
        assertEquals("ditto", pokemon.getName());
        assertTrue(pokemon.getHeight() > 0, "Expected height to be a positive number.");
        assertTrue(pokemon.getWeight() > 0, "Expected weight to be a positive number.");
    }

    @Test
    @DisplayName("Unknown pokemon returns 404 (negative case)")
    void getUnknownPokemonReturns404() {
        given()
                .pathParam("name", "not_a_real_pokemon_12345")
                .when()
                .get("/pokemon/{name}")
                .then()
                .statusCode(404);
    }
}
