package com.eligetunumero.web.user.domain.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import com.eligetunumero.web.user.domain.exception.InvalidToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

@Service
@RequiredArgsConstructor
public class JwtTokenReaderService {

    private final SecretKey signingKey;

    public DatosUsuarioToken leerToken (String token) {

        if (token == null || token.isBlank()) {
            throw tokenInvalido(null);
        }

        String newToken = token.trim().replaceFirst("(?i)^Bearer\\s+", "");

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(newToken)
                    .getPayload();

            String subject = claims.getSubject();
            if (subject == null) {
                throw tokenInvalido(null);
            }

            Long id = Long.valueOf(subject);
            String authProvider = claims.get("authProvider", String.class);
            String providerId = claims.get("providerId", String.class);

            return new DatosUsuarioToken(id, authProvider, providerId);

        } catch (JwtException | IllegalArgumentException e) {
            throw tokenInvalido(e);
        }
    }

    private InvalidToken tokenInvalido(Exception causa) {
        return new InvalidToken(causa);
    }

    public record DatosUsuarioToken (
            Long id,
            String authProvider,
            String providerId
    ) {}

}
