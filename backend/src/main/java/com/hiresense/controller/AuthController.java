package com.hiresense.controller;

import com.hiresense.dto.AuthRequest;
import com.hiresense.dto.AuthResponse;
import com.hiresense.model.UserAccount;
import com.hiresense.service.AuthService;
import com.hiresense.service.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody AuthRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body("Email and password required");
        }
        try {
            UserAccount user = authService.signup(request.getEmail().toLowerCase(), request.getPassword());
            String token = jwtService.generateToken(user.getEmail());
            return ResponseEntity.ok(new AuthResponse(token, user.getEmail()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return ResponseEntity.badRequest().body("Email and password required");
        }
        Optional<UserAccount> userOpt = authService.authenticate(request.getEmail().toLowerCase(), request.getPassword());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        UserAccount userAccount = userOpt.get();
        String token = jwtService.generateToken(userAccount.getEmail());
        return ResponseEntity.ok(new AuthResponse(token, userAccount.getEmail()));
    }
}
