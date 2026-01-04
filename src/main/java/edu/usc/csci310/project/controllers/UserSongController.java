package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.services.UserSongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserSongController {

    private final UserSongService userSongService;

    @Autowired
    public UserSongController(UserSongService userSongService) {
        this.userSongService = userSongService;
    }

    @GetMapping("/song-metadata")
    public Map<String, String> getSongMetadata(@RequestParam("songTitle") String songTitle) {
        try {
            return userSongService.getArtistAndYearBySongTitle(songTitle);
        } catch (SQLException e) {
            return Map.of("artist", "Unknown", "year", "Unknown");
        }
    }
}
