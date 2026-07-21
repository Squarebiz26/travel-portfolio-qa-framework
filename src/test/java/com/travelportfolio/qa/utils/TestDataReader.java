package com.travelportfolio.qa.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelportfolio.qa.model.LoginCase;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Data-driven testing support: interacting with JSON, per the bootcamp's
 * "Automation Framework -> Test data driven" module.
 */
public final class TestDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestDataReader() {
    }

    public static List<LoginCase> readLoginCases(String classpathResource) {
        try (InputStream in = TestDataReader.class.getClassLoader()
                .getResourceAsStream(classpathResource)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found: " + classpathResource);
            }
            return MAPPER.readValue(in, MAPPER.getTypeFactory()
                    .constructCollectionType(List.class, LoginCase.class));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read test data: " + classpathResource, e);
        }
    }
}
