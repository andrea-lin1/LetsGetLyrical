package edu.usc.csci310.project.responses;

import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SoulmateEnemyResponseTest {

    @Test
    void testConstructorAndGetters() {
        // Setup test data
        String testUser = "testUser";
        List<Map<String, Object>> testSongs = new ArrayList<>();
        Map<String, Object> song1 = new HashMap<>();
        song1.put("title", "Song 1");
        song1.put("artist", "Artist 1");
        testSongs.add(song1);
        boolean testMutual = true;

        // Create instance using constructor
        SoulmateEnemyResponse response = new SoulmateEnemyResponse(testUser, testSongs, testMutual);

        // Test getters
        assertEquals(testUser, response.getUser());
        assertEquals(testSongs, response.getFavoriteSongs());
        assertTrue(response.isMutual());
    }

    @Test
    void testSetters() {
        // Create instance with initial values
        SoulmateEnemyResponse response = new SoulmateEnemyResponse("user1", new ArrayList<>(), false);

        // Test setters
        String newUser = "newUser";
        response.setUser(newUser);
        assertEquals(newUser, response.getUser());

        List<Map<String, Object>> newSongs = new ArrayList<>();
        Map<String, Object> song = new HashMap<>();
        song.put("title", "New Song");
        newSongs.add(song);
        response.setFavoriteSongs(newSongs);
        assertEquals(newSongs, response.getFavoriteSongs());

        response.setMutual(true);
        assertTrue(response.isMutual());
    }

    @Test
    void testIsMutualWithFalse() {
        // Test with false value
        SoulmateEnemyResponse response = new SoulmateEnemyResponse("user", new ArrayList<>(), false);
        assertFalse(response.isMutual());
    }
}