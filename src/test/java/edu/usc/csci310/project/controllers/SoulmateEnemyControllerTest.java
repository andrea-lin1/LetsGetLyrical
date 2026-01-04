
package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.responses.SoulmateEnemyResponse;
import edu.usc.csci310.project.services.SoulmateEnemyService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SoulmateEnemyControllerTest {

    private SoulmateEnemyService soulmateEnemyService;
    private SoulmateEnemyController controller;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        soulmateEnemyService = mock(SoulmateEnemyService.class);
        controller = new SoulmateEnemyController(soulmateEnemyService);
        session = mock(HttpSession.class);
    }

    @Test
    void testGetSoulmateSuccess() throws Exception {
        // Setup
        Integer userId = 1;
        when(session.getAttribute("userId")).thenReturn(userId);

        SoulmateEnemyResponse expectedResponse = new SoulmateEnemyResponse(
                "testUser", new ArrayList<>(), true
        );
        when(soulmateEnemyService.findMatch(userId, true)).thenReturn(expectedResponse);

        // Execute
        ResponseEntity<?> response = controller.getSoulmate(session);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
    }

    @Test
    void testGetSoulmateNotLoggedIn() {
        // Setup
        when(session.getAttribute("userId")).thenReturn(null);

        // Execute
        ResponseEntity<?> response = controller.getSoulmate(session);

        // Verify
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertEquals("user is not logged in to fing their soulmate", responseBody.get("error"));
    }

    @Test
    void testGetSoulmateSQLException() throws Exception {
        // Setup
        Integer userId = 1;
        when(session.getAttribute("userId")).thenReturn(userId);
        when(soulmateEnemyService.findMatch(userId, true))
                .thenThrow(new SQLException("Database error"));

        // Execute
        ResponseEntity<?> response = controller.getSoulmate(session);

        // Verify
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertTrue(responseBody.get("error").contains("Failed to find soulmate"));
    }

    @Test
    void testGetEnemySuccess() throws Exception {
        // Setup
        Integer userId = 1;
        when(session.getAttribute("userId")).thenReturn(userId);

        SoulmateEnemyResponse expectedResponse = new SoulmateEnemyResponse(
                "testUser", new ArrayList<>(), false
        );
        when(soulmateEnemyService.findMatch(userId, false)).thenReturn(expectedResponse);

        // Execute
        ResponseEntity<?> response = controller.getEnemy(session);

        // Verify
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
    }

    @Test
    void testGetEnemyNotLoggedIn() {
        // Setup
        when(session.getAttribute("userId")).thenReturn(null);

        // Execute
        ResponseEntity<?> response = controller.getEnemy(session);

        // Verify
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertEquals("user not logged in to find enemy", responseBody.get("error"));
    }

    @Test
    void testGetEnemySQLException() throws Exception {
        // Setup
        Integer userId = 1;
        when(session.getAttribute("userId")).thenReturn(userId);
        when(soulmateEnemyService.findMatch(userId, false))
                .thenThrow(new SQLException("Database error"));

        // Execute
        ResponseEntity<?> response = controller.getEnemy(session);

        // Verify
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, String> responseBody = (Map<String, String>) response.getBody();
        assertTrue(responseBody.get("error").contains("Failed to find enemy"));
    }
}