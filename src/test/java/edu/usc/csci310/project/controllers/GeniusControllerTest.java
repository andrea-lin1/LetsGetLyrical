package edu.usc.csci310.project.controllers;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.http.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeniusControllerTest {

    @Mock
    private HttpSession session;

    private GeniusController geniusController;
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        geniusController = new GeniusController(restTemplate);
    }

    @Test
    void searchGenius_success() {
        ResponseEntity<Object> mockResponse = new ResponseEntity<>("Search OK", HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(mockResponse);

        ResponseEntity<Object> response = geniusController.searchGenius("kendrick");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Search OK", response.getBody());
    }

    @Test
    void searchGenius_nullQuery_throws() {
        ResponseEntity<Object> response = geniusController.searchGenius(null);
        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Error accessing Genius API"));
    }

    @Test
    void getArtistSongs_success() {
        ResponseEntity<Object> mockResponse = new ResponseEntity<>("Songs OK", HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(mockResponse);

        ResponseEntity<Object> response = geniusController.getArtistSongs("123", 5, 1);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Songs OK", response.getBody());
    }

    @Test
    void getArtistSongs_failureInExchange() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenThrow(new RuntimeException("API failed"));

        ResponseEntity<Object> response = geniusController.getArtistSongs("bad", 5, 1);
        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Error accessing Genius API"));
    }

    @Test
    void getSongDetails_success() {
        ResponseEntity<Object> mockResponse = new ResponseEntity<>("Details OK", HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenReturn(mockResponse);

        ResponseEntity<Object> response = geniusController.getSongDetails("456");
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Details OK", response.getBody());
    }

    @Test
    void getSongDetails_failure() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(Object.class)))
                .thenThrow(new RuntimeException("Something went wrong"));

        ResponseEntity<Object> response = geniusController.getSongDetails("456");
        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Error accessing Genius API"));
    }

    @Test
    void makeAuthenticatedRequest_success() {
        String url = "https://api.genius.com/test";
        ResponseEntity<Object> mockResponse = new ResponseEntity<>("Request OK", HttpStatus.OK);

        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), any(HttpEntity.class), eq(Object.class)))
                .thenReturn(mockResponse);

        ResponseEntity<Object> response = geniusController.makeAuthenticatedRequest(url);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Request OK", response.getBody());
    }

    @Test
    void makeAuthenticatedRequest_exception() {
        String url = "https://api.genius.com/test";
        when(restTemplate.exchange(eq(url), eq(HttpMethod.GET), any(HttpEntity.class), eq(Object.class)))
                .thenThrow(new RuntimeException("Failure"));

        ResponseEntity<Object> response = geniusController.makeAuthenticatedRequest(url);
        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Error accessing Genius API"));
    }
        @Test
        void testDefaultConstructor() {
            // Act - Create instance using the default constructor
            GeniusController controller = new GeniusController();

            // Assert - Check that a RestTemplate was created and assigned
            Object restTemplateField = ReflectionTestUtils.getField(controller, "restTemplate");

            // Verify the field is not null
            assertNotNull(restTemplateField, "RestTemplate should not be null");

            // Verify it's an instance of RestTemplate
            assertTrue(restTemplateField instanceof RestTemplate, "Field should be an instance of RestTemplate");
        }
}
