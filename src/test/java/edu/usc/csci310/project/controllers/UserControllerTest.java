package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.responses.UserIdResponse;
import edu.usc.csci310.project.services.UserService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.sql.SQLException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    private UserController userController;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        userController = new UserController(userService);
    }

    @Test
    void signup_successful() throws SQLException {
        UserRequest request = new UserRequest();
        request.setUsername("testUser");
        request.setPassword("securePassword");

        when(userService.addUser(any(UserRequest.class))).thenReturn(1);

        ResponseEntity<UserIdResponse> response;
        try {
            response = userController.signup(request);
            assertEquals(200, response.getStatusCodeValue());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().getId());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void login_successful() throws SQLException {
        UserRequest request = new UserRequest();
        request.setUsername("testUser");
        request.setPassword("securePassword");
        HttpSession mockSession = mock(HttpSession.class);

        when(userService.checkUserExistsLogin(any(UserRequest.class))).thenReturn(1);

        try {
            ResponseEntity<UserIdResponse> response = userController.login(request, mockSession);
            assertEquals(200, response.getStatusCodeValue());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().getId());
            verify(mockSession).setAttribute("userId", 1);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void login_failed_invalidCredentials() throws Exception {
        UserRequest request = new UserRequest();
        request.setUsername("nonExistentUser");
        request.setPassword("wrongPassword");
        HttpSession mockSession = mock(HttpSession.class);
        when(userService.checkUserExistsLogin(any(UserRequest.class))).thenReturn(-1);
        ResponseEntity<UserIdResponse> response = userController.login(request, mockSession);
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(-1, response.getBody().getId());
        verify(mockSession, never()).setAttribute(eq("userId"), anyInt());
    }

    @Test
    void signOut_successful() {
        HttpSession mockSession = mock(HttpSession.class);

        ResponseEntity<Map<String, String>> response = userController.signOut(mockSession);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Successfully signed out", response.getBody().get("message"));

        verify(mockSession).setAttribute("userId", null);
        verify(mockSession).invalidate();
    }

    @Test
    void checkAuthentication_authenticated() {
        HttpSession mockSession = mock(HttpSession.class);
        when(mockSession.getAttribute("userId")).thenReturn(1);

        ResponseEntity<?> response = userController.checkAuthentication(mockSession);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof Map);
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) responseBody.get("authenticated"));
        assertEquals(1, responseBody.get("userId"));
    }

    @Test
    void checkAuthentication_notAuthenticated() {
        HttpSession mockSession = mock(HttpSession.class);
        when(mockSession.getAttribute("userId")).thenReturn(null);

        ResponseEntity<?> response = userController.checkAuthentication(mockSession);

        assertEquals(401, response.getStatusCode().value());
        assertTrue(response.getBody() instanceof Map);
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) responseBody.get("authenticated"));
    }
}


