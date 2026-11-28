package com.eligetunumero.web.common.config;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;

/**
 * Esto no es Spring Security, es solo configuración normal de Spring para
 * armar una única SecretKey (a partir de un secreto en Base64 en
 * application.properties) y compartirla entre el servicio que crea tokens
 * y el que los lee. Si usaran claves distintas, ningún token verificaría.
 */

@Configuration
public class JwtConfig {

    @Value("${jwt.secret}")
    private String secretoBase64;

    // HS256 exige una clave de al menos 256 bits (32 bytes).
    private static final int BYTES_MINIMOS = 32;

    @Bean
    public SecretKey jwtSigningKey() {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secretoBase64.trim());
        } catch (RuntimeException e) {
            throw new IllegalStateException("jwt.secret no es un Base64 válido", e);
        }

        if (keyBytes.length < BYTES_MINIMOS) {
            throw new IllegalStateException(
                    "jwt.secret debe tener al menos 256 bits (32 bytes) una vez decodificado; tiene "
                            + (keyBytes.length * 8) + ". Generá una con: openssl rand -base64 32");
        }

        return Keys.hmacShaKeyFor(keyBytes);
    }
}
