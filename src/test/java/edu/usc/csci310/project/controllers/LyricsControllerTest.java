package edu.usc.csci310.project.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.net.URI;
import java.net.http.HttpClient.Builder;

class LyricsControllerTest {

    private LyricsController lyricsController;

    @BeforeEach
    void setUp() {
        lyricsController = new LyricsController();
    }

    @Test
    void getLyrics_success() throws Exception {
        // Setup mock for HttpClient and HttpResponse
        HttpClient mockClient = mock(HttpClient.class);
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        HttpRequest expectedRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://api.lyrics.ovh/v1/Seventeen/Darl%2Bing"))
                .build();

        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("Lyrics of Darl+ing");
        when(mockClient.send(any(), eq(HttpResponse.BodyHandlers.ofString()))).thenReturn(mockResponse);

        // Spy the controller and inject the mock client
        LyricsController controllerSpy = spy(new LyricsController());
        doReturn(mockClient).when(controllerSpy).createClient();  // override method below

        ResponseEntity<String> response = controllerSpy.getLyrics("Seventeen", "Darl+ing");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Lyrics of Darl+ing", response.getBody());
    }

    @Test
    void getLyrics_exceptionThrown_returns500() {
        // Spy the controller and simulate an exception on send
        LyricsController controllerSpy = spy(new LyricsController());

        // Inject a client that throws
        HttpClient mockClient = mock(HttpClient.class);
        try {
            when(mockClient.send(any(), eq(HttpResponse.BodyHandlers.ofString())))
                    .thenThrow(new RuntimeException("Boom"));
        } catch (Exception e) {
            // will not happen
        }

        doReturn(mockClient).when(controllerSpy).createClient();

        ResponseEntity<String> response = controllerSpy.getLyrics("any", "thing");

        assertEquals(500, response.getStatusCodeValue());
        assertEquals("Error fetching lyrics.", response.getBody());
    }
    @Test
    void createClient_returnsHttpClientInstance() {
        LyricsController controller = new LyricsController();
        HttpClient client = controller.createClient();

        assertNotNull(client);
        assertTrue(client instanceof HttpClient);
    }



}
