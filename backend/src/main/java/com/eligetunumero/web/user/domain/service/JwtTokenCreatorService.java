package com.eligetunumero.web.user.domain.service;

import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtTokenCreatorService {

    private static final Duration DURACION_TOKEN = Duration.ofHours(24);
    private final SecretKey signingKey;

    public String crearToken(Long id, String authProvider, String providerId) {

        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("authProvider", authProvider)
                .claim("providerId", providerId)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(DURACION_TOKEN)))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

}
