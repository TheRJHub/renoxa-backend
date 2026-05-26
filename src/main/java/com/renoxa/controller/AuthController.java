package com.renoxa.controller;

import com.renoxa.model.User;
import com.renoxa.repository.UserRepository;
import com.renoxa.security.JwtUtil;
import com.renoxa.service.AuthService;
import lombok.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    // ─── POST /api/auth/register ──────────────
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> body) {
        try {
            User user = authService.register(
                body.get("username"),
                body.get("email"),
                body.get("password"),
                body.get("fullName")
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "message", "Registration successful!",
                    "username", user.getUsername(),
                    "userId", user.getId()
                ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // ─── POST /api/auth/login ─────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body) {
        try {
            String token = authService.login(
                body.get("username"),
                body.get("password")
            );

            User user = userRepository
                .findByUsername(body.get("username"))
                .orElseThrow();

            return ResponseEntity.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "fullName", user.getFullName() != null ? user.getFullName() : "",
                "userId", user.getId(),
                "platformId", user.getPlatformId() != null ? user.getPlatformId() : "",
                "bio", user.getBio() != null ? user.getBio() : "",
                "statusMessage", user.getStatusMessage() != null ? user.getStatusMessage() : "",
                "message", "Login successful!"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(
                HttpStatus.UNAUTHORIZED)
                .body(Map.of("error",
                    "Invalid username or password"));
        }
    }

    // ─── POST /api/auth/logout ────────────────
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        authService.logout(username);
        return ResponseEntity.ok(
            Map.of("message", "Logged out successfully"));
    }

    // ─── PUT /api/auth/me ─────────────────────
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        
        User updated = authService.updateProfile(
            username, 
            body.get("fullName"),
            body.get("bio"),
            body.get("statusMessage")
        );
        
        return ResponseEntity.ok(updated);
    }

    // ─── GET /api/auth/me ─────────────────────
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        return userRepository.findByUsername(username)
            .map(user -> ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "fullName", user.getFullName() != null ? user.getFullName() : "",
                "platformId", user.getPlatformId() != null ? user.getPlatformId() : "",
                "bio", user.getBio() != null ? user.getBio() : "",
                "statusMessage", user.getStatusMessage() != null ? user.getStatusMessage() : "",
                "status", user.getStatus().toString(),
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : ""
            )))
            .orElse(ResponseEntity.notFound().build());
    }
}
