package com.sangiya.security.auth;

import com.sangiya.security.user.AppUser;
import com.sangiya.security.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody RegisterRequest req) {
        if (userRepo.findByUsername(req.username()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "username taken"));
        }
        AppUser user = new AppUser(req.username(), encoder.encode(req.password()), Set.of("USER"));
        userRepo.save(user);
        return ResponseEntity.status(201).body(Map.of("message", "registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest req) {
        return userRepo.findByUsername(req.username())
                .filter(u -> encoder.matches(req.password(), u.getPassword()))
                .map(u -> {
                    String token = jwtService.generateToken(u.getUsername(), u.getRoles());
                    return ResponseEntity.ok(Map.of("token", token));
                })
                .orElse(ResponseEntity.status(401).body(Map.of("error", "invalid credentials")));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(Map.of(
                "username", jwtService.extractSubject(token),
                "roles", jwtService.extractRoles(token)
        ));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> adminOnly() {
        return ResponseEntity.ok(Map.of("message", "admin access granted"));
    }

    record RegisterRequest(String username, String password) {}
    record LoginRequest(String username, String password) {}
}
