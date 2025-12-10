package com.housesbackend.housesbackend.controller;

import com.housesbackend.housesbackend.dto.UserLoginResponse;
import com.housesbackend.housesbackend.model.User;
import com.housesbackend.housesbackend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        String username = body.get("username");
        String password = body.get("password");

        // Input kontrol
        if (username == null || password == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "username ve password zorunlu"));
        }

        // Kullanıcı kontrolü
        User user = userRepository.findByUsernameAndPassword(username, password).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Kullanıcı adı veya şifre yanlış"));
        }

        // DTO ile sadece username + role döndür
        UserLoginResponse dto = new UserLoginResponse(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getEmail()
        );

        return ResponseEntity.ok(dto);
    }
}