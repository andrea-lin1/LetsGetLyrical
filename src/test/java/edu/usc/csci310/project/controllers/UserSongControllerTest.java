package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.services.UserSongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.SQLException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class UserSongControllerTest {

    private UserSongService userSongService;
    private UserSongController userSongController;

    @BeforeEach
    public void setUp() {
        userSongService = mock(UserSongService.class);
        userSongController = new UserSongController(userSongService);
    }

    @Test
    public void testGetSongMetadataSuccess() throws SQLException {
        when(userSongService.getArtistAndYearBySongTitle("Test Song"))
                .thenReturn(Map.of("artist", "Artist A", "year", "2000"));

        Map<String, String> result = userSongController.getSongMetadata("Test Song");

        assertEquals("Artist A", result.get("artist"));
        assertEquals("2000", result.get("year"));
    }

    @Test
    public void testGetSongMetadataSQLException() throws SQLException {
        when(userSongService.getArtistAndYearBySongTitle("Test Song"))
                .thenThrow(new SQLException("Database error"));

        Map<String, String> result = userSongController.getSongMetadata("Test Song");

        assertEquals("Unknown", result.get("artist"));
        assertEquals("Unknown", result.get("year"));
    }
}
