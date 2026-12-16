package com.pluralsight.demo.internship.exercises.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Module 1 - Exercise 3: Writing JSON.
 * <p>
 * The answers are in src/test/resources/exercises/json. These tests do what the online JSON
 * formatter does (is it valid JSON?) and also check the checklist from step 4: strings in quotes,
 * numbers and booleans without quotes, a list, and a nested object.
 */
class Exercise3WritingJsonTest {

    private final ObjectMapper mapper = new ObjectMapper();

    private JsonNode load(String file) throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/exercises/json/" + file)) {
            return mapper.readTree(in);  // throws an exception if the JSON is invalid
        }
    }

    @Test
    void steps1to4_bestFriendHasSimpleValuesAListAndANestedObject() throws IOException {
        JsonNode friend = load("exercise-3-best-friend.json");

        // Step 1 - simple values with the right types
        assertTrue(friend.get("firstName").isTextual());
        assertTrue(friend.get("age").isNumber());
        assertTrue(friend.get("city").isTextual());
        assertTrue(friend.get("likesCoffee").isBoolean());

        // Step 2 - a list of 3 movies (text)
        JsonNode movies = friend.get("favoriteMovies");
        assertTrue(movies.isArray());
        assertEquals(3, movies.size());
        movies.forEach(movie -> assertTrue(movie.isTextual()));

        // Step 3 - a nested pet object
        JsonNode pet = friend.get("pet");
        assertTrue(pet.isObject());
        assertTrue(pet.get("name").isTextual());
        assertTrue(pet.get("animal").isTextual());
        assertTrue(pet.get("age").isNumber());
        assertTrue(pet.get("vaccinated").isBoolean());
    }

    @Test
    void step5_listOfThreeFriends() throws IOException {
        JsonNode friends = load("exercise-3-friends.json");

        assertTrue(friends.isArray());
        assertEquals(3, friends.size());
        for (JsonNode friend : friends) {
            assertTrue(friend.get("firstName").isTextual());
            assertTrue(friend.get("age").isNumber());
            assertTrue(friend.get("city").isTextual());
            assertTrue(friend.get("favoriteMovies").isArray());
            assertTrue(friend.get("favoriteMovies").size() >= 2);
            JsonNode pet = friend.get("pet");
            assertTrue(pet.isObject());
            assertTrue(pet.has("name") && pet.has("animal") && pet.has("age"));
        }
    }
}
