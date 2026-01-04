
//bridge between frotnend and backend  that defiens api endpoints and allows front end ot make http requests like get or post and get json response from backend
package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.responses.SoulmateEnemyResponse;
import edu.usc.csci310.project.services.SoulmateEnemyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class SoulmateEnemyController {

    private final SoulmateEnemyService soulmateEnemyService;

    @Autowired
    public SoulmateEnemyController(SoulmateEnemyService soulmateEnemyService) {
        this.soulmateEnemyService = soulmateEnemyService;
    }


    @GetMapping("/soulmate")
    public ResponseEntity<?> getSoulmate(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "user is not logged in to fing their soulmate"));
        }

        try {
            SoulmateEnemyResponse response = soulmateEnemyService.findMatch(userId, true);
            return ResponseEntity.ok(response);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to find soulmate: " + e.getMessage()));
        }
    }


    @GetMapping("/enemy")
    public ResponseEntity<?> getEnemy(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "user not logged in to find enemy"));
        }

        try {
            SoulmateEnemyResponse response = soulmateEnemyService.findMatch(userId, false);
            return ResponseEntity.ok(response);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to find enemy: " + e.getMessage()));
        }
    }
}
