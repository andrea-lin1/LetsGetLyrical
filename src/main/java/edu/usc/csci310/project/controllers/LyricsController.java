package edu.usc.csci310.project.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/lyrics")
public class LyricsController {
    protected HttpClient createClient() {
        return HttpClient.newHttpClient();
    }
    @GetMapping
    public ResponseEntity<String> getLyrics(@RequestParam String artist, @RequestParam String title) {
        String apiUrl = "https://api.lyrics.ovh/v1/" + URLEncoder.encode(artist, StandardCharsets.UTF_8) +
                "/" + URLEncoder.encode(title, StandardCharsets.UTF_8);

        try {
            HttpClient client = createClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return ResponseEntity.status(response.statusCode()).body(response.body());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching lyrics.");
        }
    }
}
