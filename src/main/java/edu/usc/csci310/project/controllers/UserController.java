package edu.usc.csci310.project.controllers;

import edu.usc.csci310.project.requests.UserRequest;
import edu.usc.csci310.project.responses.UserIdResponse;
import edu.usc.csci310.project.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {this.userService = userService;}

    @PostMapping("/signup")
    public ResponseEntity<UserIdResponse> signup(@RequestBody UserRequest request) throws Exception {
        int id = userService.addUser(request);
        UserIdResponse response = new UserIdResponse(id);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<UserIdResponse> login(@RequestBody UserRequest request, HttpSession session) throws Exception {
        int id = userService.checkUserExistsLogin(request);

        // Store the user ID in the session
        if (id != -1) {
            session.setAttribute("userId", id);
        }

        UserIdResponse response = new UserIdResponse(id);
        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/signout")
    public ResponseEntity<Map<String, String>> signOut(HttpSession session) {
        Map<String, String> response = new HashMap<>();

        session.setAttribute("userId", null);
        session.invalidate();

        response.put("message", "Successfully signed out");
        return ResponseEntity.ok().body(response);
    }

    @GetMapping("/check-auth")
    public ResponseEntity<?> checkAuthentication(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("authenticated", false));
        }

        return ResponseEntity.ok(Map.of("authenticated", true, "userId", userId));
    }
}