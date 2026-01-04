package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.requests.PrivacyUpdateRequest;
import edu.usc.csci310.project.requests.SongReorderRequest;
import edu.usc.csci310.project.services.UserSongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class FavoritesControllerTest {

    @Mock
    private UserSongService userSongService;

    @InjectMocks
    private FavoritesController favoritesController;

    private MockHttpSession session;
    private final Integer userId = 1;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        session = new MockHttpSession();
        session.setAttribute("userId", userId);
    }

    @Test
    public void testGetUserFavorites_Success() throws SQLException {
        // Arrange
        List<Map<String, Object>> mockSongs = new ArrayList<>();
        Map<String, Object> song = new HashMap<>();
        song.put("id", 1);
        song.put("title", "Test Song");
        song.put("artist", "Test Artist");
        mockSongs.add(song);

        when(userSongService.getSongsByUserId(userId)).thenReturn(mockSongs);

        // Act
        ResponseEntity<?> response = favoritesController.getUserFavorites(session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(mockSongs, response.getBody());
        verify(userSongService, times(1)).getSongsByUserId(userId);
    }

    @Test
    public void testGetUserFavorites_SQLException() throws SQLException {
        // Arrange
        when(userSongService.getSongsByUserId(userId)).thenThrow(new SQLException("Database error"));

        // Act
        ResponseEntity<?> response = favoritesController.getUserFavorites(session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to fetch favorites"));
    }

    @Test
    public void testDeleteSong_Success() throws SQLException {
        // Arrange
        int songId = 1;
        when(userSongService.deleteSongWithExplicitExceptionHandling(songId, userId)).thenReturn(true);

        // Act
        ResponseEntity<?> response = favoritesController.deleteSong(songId, session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertEquals("Song deleted successfully", responseBody.get("message"));
    }

    @Test
    public void testDeleteSong_Unauthorized() throws SQLException {
        // Arrange
        int songId = 1;
        when(userSongService.deleteSongWithExplicitExceptionHandling(songId, userId)).thenReturn(false);

        // Act
        ResponseEntity<?> response = favoritesController.deleteSong(songId, session);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertEquals("You don't have permission to delete this song", responseBody.get("error"));
    }

    @Test
    public void testDeleteSong_SQLException() throws SQLException {
        // Arrange
        int songId = 1;
        when(userSongService.deleteSongWithExplicitExceptionHandling(songId, userId))
                .thenThrow(new SQLException("Database error"));

        // Act
        ResponseEntity<?> response = favoritesController.deleteSong(songId, session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to delete song"));
    }

    @Test
    public void testDeleteAllSongs_Success() throws SQLException {
        // Arrange
        doNothing().when(userSongService).deleteAllSongs(userId);

        // Act
        ResponseEntity<?> response = favoritesController.deleteAllSongs(session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertEquals("All songs deleted successfully", responseBody.get("message"));
        verify(userSongService, times(1)).deleteAllSongs(userId);
    }

    @Test
    public void testDeleteAllSongs_SQLException() throws SQLException {
        // Arrange
        doThrow(new SQLException("Database error")).when(userSongService).deleteAllSongs(userId);

        // Act
        ResponseEntity<?> response = favoritesController.deleteAllSongs(session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to delete songs"));
    }

    @Test
    public void testReorderSongs_Success() throws SQLException {
        // Arrange
        SongReorderRequest request = new SongReorderRequest();
        request.setSongId1(1);
        request.setPosition1(2);
        request.setSongId2(2);
        request.setPosition2(1);

        when(userSongService.reorderSongs(
                request.getSongId1(),
                request.getPosition1(),
                request.getSongId2(),
                request.getPosition2(),
                userId
        )).thenReturn(true);

        // Act
        ResponseEntity<?> response = favoritesController.reorderSongs(request, session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertEquals("Songs reordered successfully", responseBody.get("message"));
    }

    @Test
    public void testReorderSongs_Unauthorized() throws SQLException {
        // Arrange
        SongReorderRequest request = new SongReorderRequest();
        request.setSongId1(1);
        request.setPosition1(2);
        request.setSongId2(2);
        request.setPosition2(1);

        when(userSongService.reorderSongs(
                request.getSongId1(),
                request.getPosition1(),
                request.getSongId2(),
                request.getPosition2(),
                userId
        )).thenReturn(false);

        // Act
        ResponseEntity<?> response = favoritesController.reorderSongs(request, session);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertEquals("You don't have permission to reorder these songs", responseBody.get("error"));
    }

    @Test
    public void testReorderSongs_SQLException() throws SQLException {
        // Arrange
        SongReorderRequest request = new SongReorderRequest();
        request.setSongId1(1);
        request.setPosition1(2);
        request.setSongId2(2);
        request.setPosition2(1);

        when(userSongService.reorderSongs(
                request.getSongId1(),
                request.getPosition1(),
                request.getSongId2(),
                request.getPosition2(),
                userId
        )).thenThrow(new SQLException("Database error"));

        // Act
        ResponseEntity<?> response = favoritesController.reorderSongs(request, session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to reorder songs"));
    }

    @Test
    public void testGetPrivacySetting_Success() throws SQLException {
        // Arrange
        when(userSongService.getFavoritesPrivacySetting(userId)).thenReturn(true);

        // Act
        ResponseEntity<?> response = favoritesController.getPrivacySetting(session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertNotNull(responseBody);
        assertTrue((Boolean) responseBody.get("favorites_is_private"));
    }

    @Test
    public void testGetPrivacySetting_SQLException() throws SQLException {
        // Arrange
        when(userSongService.getFavoritesPrivacySetting(userId)).thenThrow(new SQLException("Database error"));

        // Act
        ResponseEntity<?> response = favoritesController.getPrivacySetting(session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to fetch privacy setting"));
    }

    @Test
    public void testUpdatePrivacySetting_Success() throws SQLException {
        // Arrange
        PrivacyUpdateRequest request = new PrivacyUpdateRequest();
        request.setFavorites_is_private(true);

        doNothing().when(userSongService).updateFavoritesPrivacySetting(userId, true);

        // Act
        ResponseEntity<?> response = favoritesController.updatePrivacySetting(request, session);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertEquals("Privacy setting updated successfully", responseBody.get("message"));
        verify(userSongService, times(1)).updateFavoritesPrivacySetting(userId, true);
    }

    @Test
    public void testUpdatePrivacySetting_SQLException() throws SQLException {
        // Arrange
        PrivacyUpdateRequest request = new PrivacyUpdateRequest();
        request.setFavorites_is_private(true);

        doThrow(new SQLException("Database error")).when(userSongService)
                .updateFavoritesPrivacySetting(userId, true);

        // Act
        ResponseEntity<?> response = favoritesController.updatePrivacySetting(request, session);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to update privacy setting"));
    }

//    @Test
//    public void testAddSongToFavorites_Success() throws Exception {
//        // Arrange
//        Map<String, String> songData = new HashMap<>();
//        songData.put("song_title", "Test Song");
//        songData.put("artist", "Test Artist");
//        songData.put("year", "2023");
//
//        doNothing().when(userSongService).addSong(userId, "Test Song", "Test Artist", "2023");
//
//        // Act
//        ResponseEntity<?> response = favoritesController.addSongToFavorites(songData, session);
//
//        // Assert
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//
//        @SuppressWarnings("unchecked")
//        Map<String, String> responseBody = (Map<String, String>) response.getBody();
//        assertNotNull(responseBody);
//        assertEquals("Song added successfully", responseBody.get("message"));
//        verify(userSongService, times(1)).addSong(userId, "Test Song", "Test Artist", "2023");
//    }
//
//    @Test
//    public void testAddSongToFavorites_Exception() throws Exception {
//        // Arrange
//        Map<String, String> songData = new HashMap<>();
//        songData.put("song_title", "Test Song");
//        songData.put("artist", "Test Artist");
//        songData.put("year", "2023");
//
//        doThrow(new RuntimeException("Service error")).when(userSongService)
//                .addSong(userId, "Test Song", "Test Artist", "2023");
//
//        // Act
//        ResponseEntity<?> response = favoritesController.addSongToFavorites(songData, session);
//
//        // Assert
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//
//        @SuppressWarnings("unchecked")
//        Map<String, String> responseBody = (Map<String, String>) response.getBody();
//        assertNotNull(responseBody);
//        assertTrue(responseBody.containsKey("error"));
//        assertTrue(responseBody.get("error").contains("Failed to add song"));
//    }

    @Test
    public void testAddSongToFavorites_Success() throws Exception {
        Map<String, String> songData = new HashMap<>();
        songData.put("song_title", "Test Song");
        songData.put("artist", "Test Artist");
        songData.put("year", "2023");

        when(userSongService.addSong(userId, "Test Song", "Test Artist", "2023")).thenReturn(true);

        ResponseEntity<?> response = favoritesController.addSongToFavorites(songData, session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertEquals("Song added successfully", responseBody.get("message"));
    }

    @Test
    public void testAddSongToFavorites_AlreadyExists() throws Exception {
        Map<String, String> songData = new HashMap<>();
        songData.put("song_title", "Test Song");
        songData.put("artist", "Test Artist");
        songData.put("year", "2023");

        when(userSongService.addSong(userId, "Test Song", "Test Artist", "2023")).thenReturn(false);

        ResponseEntity<?> response = favoritesController.addSongToFavorites(songData, session);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertEquals("Song already exists in favorites", responseBody.get("error"));
    }

    @Test
    public void testAddSongToFavorites_Exception() throws Exception {
        Map<String, String> songData = new HashMap<>();
        songData.put("song_title", "Test Song");
        songData.put("artist", "Test Artist");
        songData.put("year", "2023");

        when(userSongService.addSong(userId, "Test Song", "Test Artist", "2023")).thenThrow(new RuntimeException("Service error"));

        ResponseEntity<?> response = favoritesController.addSongToFavorites(songData, session);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertNotNull(responseBody);
        assertTrue(responseBody.containsKey("error"));
        assertTrue(responseBody.get("error").contains("Failed to add song"));
    }
}