package com.kelompok1.finance.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kelompok1.finance.entity.User;
import com.kelompok1.finance.repository.UserRepository;
import com.kelompok1.finance.security.JwtUtil;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;

    }

    public User registerUser(User user) {
        // Cek apakah email sudah dipakai (Opsional tapi direkomendasikan)
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email sudah terdaftar!");
        }

        // HASHING PASSWORD: Ubah "rahasia123" menjadi "$2a$10$X..."
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        return userRepository.save(user);
    }

    public String loginUser(String email, String password) {
        // 1. Cari user di database
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Akun dengan email ini tidak ditemukan!"));

        // 2. Cocokkan password menggunakan mesin BCrypt
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Password salah!");
        }

        // 3. Jika cocok, cetak dan kembalikan tiket JWT
        return jwtUtil.generateToken(email);
    }
}