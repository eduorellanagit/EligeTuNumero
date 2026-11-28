package com.eligetunumero.web.user.domain.service;

import com.eligetunumero.web.user.domain.port.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class GenerateSlugService {

    private static final int LARGO_MAXIMO_BASE = 60;
    private static final int LARGO_SUFIJO = 6;
    private static final String CARACTERES_SUFIJO = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;

    public String createSlug(String email) {

        String base = normalizar(parteLocal(email));
        if (base.isEmpty()) {
            base = "usuario";
        }

        String slug = base;
        while (userRepository.existsBySlug(slug)) {
            slug = base + "-" + sufijoAleatorio();
        }

        return slug;
    }

    private String parteLocal(String email) {
        if (email == null) {
            return "";
        }
        int index = email.indexOf('@');
        return index > 0 ? email.substring(0, index) : email;
    }

    private String normalizar(String texto) {
        String slug = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (slug.length() > LARGO_MAXIMO_BASE) {
            slug = slug.substring(0, LARGO_MAXIMO_BASE).replaceAll("-+$", "");
        }
        return slug;
    }

    private String sufijoAleatorio() {
        StringBuilder sufijo = new StringBuilder(LARGO_SUFIJO);
        for (int i = 0; i < LARGO_SUFIJO; i++) {
            sufijo.append(CARACTERES_SUFIJO.charAt(RANDOM.nextInt(CARACTERES_SUFIJO.length())));
        }
        return sufijo.toString();
    }

}
