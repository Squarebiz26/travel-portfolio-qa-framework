package com.travelportfolio.qa.model.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Maps the fields we care about from PokeAPI's GET /pokemon/{name}
 * response. @JsonIgnoreProperties lets Jackson skip the many fields of
 * the real response we don't need instead of failing on them.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PokemonResponse {

    private String name;
    private int height;
    private int weight;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }
}
