package com.kelompok1.finance.controller;

import com.kelompok1.finance.dto.LoginRequestDTO;
import com.kelompok1.finance.dto.RegisterRequestDTO;
import com.kelompok1.finance.entity.User;
import com.kelompok1.finance.security.JwtResponseDTO;
import com.kelompok1.finance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequestDTO request) {
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(request.getPassword()); // Masih plain text saat ditangkap

        userService.registerUser(newUser); // Di-hash di dalam Service

        return ResponseEntity.status(HttpStatus.CREATED).body("Registrasi berhasil! Silakan cek database.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        try {
            // Minta tiket JWT dari Service
            String token = userService.loginUser(request.getEmail(), request.getPassword());
            
            // Kembalikan token ke Frontend
            return ResponseEntity.ok(new JwtResponseDTO(token));
        } catch (RuntimeException e) {
            // Jika email/password salah, kembalikan error 401 Unauthorized
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
}