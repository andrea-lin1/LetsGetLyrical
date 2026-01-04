package edu.usc.csci310.project.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/genius")
public class GeniusController {

    @Value("${genius.access.token}")
    private String geniusAccessToken;

    private final RestTemplate restTemplate;

    public GeniusController() {
        this.restTemplate = new RestTemplate();
    }

    public GeniusController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/search")
    public ResponseEntity<Object> searchGenius(@RequestParam String q) {
        try {
            String url = "https://api.genius.com/search?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8.toString());
            return makeAuthenticatedRequest(url);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error accessing Genius API: " + e.getMessage());
        }
    }

    @GetMapping("/artist/{id}/songs")
    public ResponseEntity<Object> getArtistSongs(
            @PathVariable String id,
            @RequestParam(defaultValue = "5") int per_page,
            @RequestParam(defaultValue = "1") int page) {
        String url = "https://api.genius.com/artists/" + id + "/songs?per_page=" + per_page + "&page=" + page + "&sort=popularity";
        return makeAuthenticatedRequest(url);
    }

    @GetMapping("/songs/{id}")
    public ResponseEntity<Object> getSongDetails(@PathVariable String id) {
        String url = "https://api.genius.com/songs/" + id;
        return makeAuthenticatedRequest(url);
    }

    protected ResponseEntity<Object> makeAuthenticatedRequest(String url) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", geniusAccessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);
            return restTemplate.exchange(url, HttpMethod.GET, entity, Object.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error accessing Genius API: " + e.getMessage());
        }
    }
}