package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.requests.PrivacyUpdateRequest;
import edu.usc.csci310.project.requests.SongReorderRequest;
import edu.usc.csci310.project.services.UserSongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class FavoritesController {

    private final UserSongService userSongService;

    @Autowired
    public FavoritesController(UserSongService userSongService) {
        this.userSongService = userSongService;
    }

    /**
     * Get the current user's favorite songs
     */
    @GetMapping("/favorites")
    public ResponseEntity<?> getUserFavorites(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            List<Map<String, Object>> songs = userSongService.getSongsByUserId(userId);
            return ResponseEntity.ok(songs);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch favorites: " + e.getMessage()));
        }
    }

    /**
     * Delete a specific song from favorites
     */
    @DeleteMapping("/favorites/{songId}")
    public ResponseEntity<?> deleteSong(@PathVariable int songId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            boolean deleted = userSongService.deleteSongWithExplicitExceptionHandling(songId, userId);
            if (deleted) {
                return ResponseEntity.ok(Map.of("message", "Song deleted successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "You don't have permission to delete this song"));
            }
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete song: " + e.getMessage()));
        }
    }

    /**
     * Delete all songs from favorites
     */
    @DeleteMapping("/favorites")
    public ResponseEntity<?> deleteAllSongs(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            userSongService.deleteAllSongs(userId);
            return ResponseEntity.ok(Map.of("message", "All songs deleted successfully"));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete songs: " + e.getMessage()));
        }
    }

    /**
     * Reorder songs in favorites
     */
    @PostMapping("/favorites/reorder")
    public ResponseEntity<?> reorderSongs(@RequestBody SongReorderRequest request, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            boolean updated = userSongService.reorderSongs(
                    request.getSongId1(),
                    request.getPosition1(),
                    request.getSongId2(),
                    request.getPosition2(),
                    userId
            );

            if (updated) {
                return ResponseEntity.ok(Map.of("message", "Songs reordered successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "You don't have permission to reorder these songs"));
            }
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to reorder songs: " + e.getMessage()));
        }
    }

    /**
     * Get the user's privacy setting
     */
    @GetMapping("/privacy")
    public ResponseEntity<?> getPrivacySetting(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            boolean isPrivate = userSongService.getFavoritesPrivacySetting(userId);
            return ResponseEntity.ok(Map.of("favorites_is_private", isPrivate));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch privacy setting: " + e.getMessage()));
        }
    }

    /**
     * Update the user's privacy setting
     */
    @PostMapping("/privacy")
    public ResponseEntity<?> updatePrivacySetting(@RequestBody PrivacyUpdateRequest request, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            userSongService.updateFavoritesPrivacySetting(userId, request.isFavorites_is_private());
            return ResponseEntity.ok(Map.of("message", "Privacy setting updated successfully"));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update privacy setting: " + e.getMessage()));
        }
    }

//    @PostMapping("/favorites")
//    public ResponseEntity<?> addSongToFavorites(@RequestBody Map<String, String> songData, HttpSession session) {
//        Integer userId = (Integer) session.getAttribute("userId");
//        try {
//            String title = songData.get("song_title");
//            String artist = songData.get("artist");
//            String year = songData.get("year"); // Optional
//
//            userSongService.addSong(userId, title, artist, year);
//            return ResponseEntity.ok(Map.of("message", "Song added successfully"));
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("error", "Failed to add song: " + e.getMessage()));
//        }
//    }

    @PostMapping("/favorites")
    public ResponseEntity<?> addSongToFavorites(@RequestBody Map<String, String> songData, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        try {
            String title = songData.get("song_title");
            String artist = songData.get("artist");
            String year = songData.get("year");

            boolean added = userSongService.addSong(userId, title, artist, year);
            if (added) {
                return ResponseEntity.ok(Map.of("message", "Song added successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "Song already exists in favorites"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to add song: " + e.getMessage()));
        }
    }


}