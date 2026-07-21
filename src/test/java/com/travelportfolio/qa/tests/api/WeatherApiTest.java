package com.travelportfolio.qa.tests.api;

import com.travelportfolio.qa.config.ConfigReader;
import com.travelportfolio.qa.listeners.TestLifecycleExtension;
import com.travelportfolio.qa.model.api.WeatherResponse;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * API-layer testing (REST Assured) against Open-Meteo -- a free, public,
 * stable weather forecast API with no auth required. Complements
 * PokemonApiTest with a query-parameter-driven GET and a nested JSON
 * object in the response, plus an invalid-input negative case.
 */
@DisplayName("Open-Meteo - GET /v1/forecast")
@ExtendWith(TestLifecycleExtension.class)
class WeatherApiTest {

    @BeforeAll
    static void setBaseUri() {
        RestAssured.baseURI = ConfigReader.get("api.weather.baseUrl");
    }

    @Test
    @DisplayName("Valid coordinates return current weather data")
    void getCurrentWeatherForValidCoordinates() {
        Response response = given()
                .queryParam("latitude", 47.53)
                .queryParam("longitude", -122.03)
                .queryParam("current_weather", true)
                .when()
                .get()
                .then()
                .statusCode(200)
                .body("current_weather", notNullValue())
                .body("current_weather.temperature", notNullValue())
                .extract().response();

        WeatherResponse weather = response.as(WeatherResponse.class);
        assertNotNull(weather.getCurrentWeather(),
                "Expected a current_weather object in the response.");
    }

    @Test
    @DisplayName("Invalid latitude returns a client error (negative case)")
    void getWeatherForInvalidLatitudeReturnsError() {
        given()
                .queryParam("latitude", "not_a_number")
                .queryParam("longitude", -122.03)
                .queryParam("current_weather", true)
                .when()
                .get()
                .then()
                .statusCode(greaterThanOrEqualTo(400));
    }
}
