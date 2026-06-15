package com.kelompok1.finance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    // Kunci Rahasia untuk stempel tiket (Idealnya disimpan di file .env, bukan di hardcode)
    // Kunci ini otomatis digenerate secara aman oleh algoritma HS256
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    // Masa berlaku tiket: 1 Hari (dalam satuan milidetik)
    private final long jwtExpirationMs = 86400000;

    // Method untuk MENCETAK TIKET
    public String generateToken(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setSubject(email) // Data utama yang disimpan di token
                .setIssuedAt(now) // Waktu cetak
                .setExpiration(expiryDate) // Waktu hangus
                .signWith(key) // Stempel rahasia
                .compact();
    }

    // Method untuk MEMBACA ISI TIKET
    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    // Method untuk MENGECEK KEASLIAN TIKET
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true; // Tiket asli dan belum hangus
        } catch (Exception ex) {
            return false; // Tiket palsu atau sudah hangus
        }
    }
}