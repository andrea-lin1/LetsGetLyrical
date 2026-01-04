package edu.usc.csci310.project.controllers;
import edu.usc.csci310.project.requests.FriendsRequest;
import edu.usc.csci310.project.services.FriendsService;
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
public class FriendsController {

    private final FriendsService friendsService;

    @Autowired
    public FriendsController(FriendsService friendsService) {this.friendsService = friendsService;}

    @PatchMapping("/addfriend")
    public ResponseEntity<?> addFriend(@RequestBody FriendsRequest friendRequest, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");

        try{
            friendsService.addFriend(userId, friendRequest.getFriendName());
            return ResponseEntity.ok(Map.of("message", "Friend added sucessfully"));

        } catch (SQLException e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to add friend: " + e.getMessage()));
        }
    }

    @GetMapping("/friends")
    public ResponseEntity<?> getFriends(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "You must be logged in to view friends"));
        }

        try {
            String[] friendsList = friendsService.getFriendsList(userId);
            return ResponseEntity.ok(friendsList);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch friends: " + e.getMessage()));
        }
    }

    @GetMapping("/checkFavoritesPrivacy")
    public ResponseEntity<Map<String, Boolean>> checkFavoritesPrivacy(@RequestParam String username) {
        try {
            boolean isPrivate = friendsService.isFavoritesPrivate(username);
            return ResponseEntity.ok(Map.of("isPrivate", isPrivate));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("isPrivate", true));
        }
    }

    @GetMapping("/friend-favorites")
    public ResponseEntity<?> getFriendFavorites(@RequestParam String username) {
        try {
            List<String> favorites = friendsService.getPublicFavorites(username);
            return ResponseEntity.ok(favorites);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/current-favorites")
    public ResponseEntity<?> getCurrentFriendFavorites(@RequestParam String username) {
        try {
            List<String> favorites = friendsService.getPrivateFavorites(username);
            return ResponseEntity.ok(favorites);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/current-username")
    public ResponseEntity<?> getCurrentUsername(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "You must be logged in"));
        }

        try {
            String username = friendsService.getUsernameById(userId);
            return ResponseEntity.ok(Map.of("username", username));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to get username: " + e.getMessage()));
        }
    }
}
