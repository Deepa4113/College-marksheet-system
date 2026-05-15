package com.college.marks.controller;

import com.college.marks.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        try {
            String username = req.get("username");
            String password = req.get("password");
            String role     = req.get("role");

            if (username == null || password == null || role == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "username, password and role are required"
                ));
            }

            Map<String, Object> result = authService.login(username, password, role);
            return ResponseEntity.ok(Map.of("success", true, "data", result));

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}
