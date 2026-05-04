package com.xch.myblog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final Key key;
    private final long expiresSeconds;

    public JwtService(
            @Value("${myblog.jwt.secret}") String secret,
            @Value("${myblog.jwt.expiresSeconds}") long expiresSeconds
    ) {
        // HS256：HMAC 的 key
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiresSeconds = expiresSeconds;
    }

    public String generateToken(Long uid, String username, String role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expiresSeconds);

        return Jwts.builder()
                .setSubject(String.valueOf(uid))
                .claim("uid", uid)
                .claim("username", username)
                .claim("role", role)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

