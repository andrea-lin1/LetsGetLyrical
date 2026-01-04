package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.requests.FriendsRequest;
import edu.usc.csci310.project.services.FriendsService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import java.sql.SQLException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FriendsControllerTest {

    private FriendsService friendsService;
    private FriendsController friendsController;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        friendsService = mock(FriendsService.class);
        friendsController = new FriendsController(friendsService);
        session = mock(HttpSession.class);
    }

    @Test
    void addFriend_success() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);

        FriendsRequest request = new FriendsRequest();
        request.setFriendName("friendUsername");

        ResponseEntity<?> response = friendsController.addFriend(request, session);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("message").toString().contains("Friend added sucessfully"));
        verify(friendsService).addFriend(1, "friendUsername");
    }

    @Test
    void addFriend_sqlException() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);

        FriendsRequest request = new FriendsRequest();
        request.setFriendName("friendUsername");

        doThrow(new SQLException("DB error")).when(friendsService).addFriend(anyInt(), anyString());

        ResponseEntity<?> response = friendsController.addFriend(request, session);

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Failed to add friend"));
    }

    @Test
    void getFriends_success() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);
        when(friendsService.getFriendsList(1)).thenReturn(new String[]{"friend1", "friend2"});

        ResponseEntity<?> response = friendsController.getFriends(session);

        assertEquals(200, response.getStatusCodeValue());
        assertArrayEquals(new String[]{"friend1", "friend2"}, (String[]) response.getBody());
    }

    @Test
    void getFriends_userNotLoggedIn() {
        when(session.getAttribute("userId")).thenReturn(null);

        ResponseEntity<?> response = friendsController.getFriends(session);

        assertEquals(401, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("You must be logged in"));
        verifyNoInteractions(friendsService);
    }

    @Test
    void getFriends_sqlException() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);
        when(friendsService.getFriendsList(1)).thenThrow(new SQLException("DB error"));

        ResponseEntity<?> response = friendsController.getFriends(session);

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Failed to fetch friends"));
    }

    @Test
    void checkFavoritesPrivacy_success() throws SQLException {
        when(friendsService.isFavoritesPrivate("friend1")).thenReturn(false);

        ResponseEntity<Map<String, Boolean>> response = friendsController.checkFavoritesPrivacy("friend1");

        assertEquals(200, response.getStatusCodeValue());
        assertFalse(response.getBody().get("isPrivate"));
    }

    @Test
    void checkFavoritesPrivacy_sqlException() throws SQLException {
        when(friendsService.isFavoritesPrivate("friend1")).thenThrow(new SQLException("DB error"));

        ResponseEntity<Map<String, Boolean>> response = friendsController.checkFavoritesPrivacy("friend1");

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().get("isPrivate")); // Should default to true if error
    }

    @Test
    void getFriendFavorites_success() throws SQLException {
        when(friendsService.getPublicFavorites("friend1")).thenReturn(List.of("Song1", "Song2"));

        ResponseEntity<?> response = friendsController.getFriendFavorites("friend1");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(List.of("Song1", "Song2"), response.getBody());
    }

    @Test
    void getFriendFavorites_sqlException() throws SQLException {
        when(friendsService.getPublicFavorites("friend1")).thenThrow(new SQLException("Favorites private"));

        ResponseEntity<?> response = friendsController.getFriendFavorites("friend1");

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Favorites private"));
    }

    @Test
    void getCurrentUsername_success() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);
        when(friendsService.getUsernameById(1)).thenReturn("Alice");

        ResponseEntity<?> response = friendsController.getCurrentUsername(session);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Alice", ((Map<?, ?>) response.getBody()).get("username"));
    }

    @Test
    void getCurrentUsername_userNotLoggedIn() {
        when(session.getAttribute("userId")).thenReturn(null);

        ResponseEntity<?> response = friendsController.getCurrentUsername(session);

        assertEquals(401, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("You must be logged in"));
    }

    @Test
    void getCurrentUsername_sqlException() throws SQLException {
        when(session.getAttribute("userId")).thenReturn(1);
        when(friendsService.getUsernameById(1)).thenThrow(new SQLException("DB error"));

        ResponseEntity<?> response = friendsController.getCurrentUsername(session);

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(((Map<?, ?>) response.getBody()).get("error").toString().contains("Failed to get username"));
    }
}