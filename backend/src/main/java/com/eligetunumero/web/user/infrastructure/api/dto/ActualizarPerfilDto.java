package com.eligetunumero.web.user.infrastructure.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActualizarPerfilDto (

        @NotBlank @Size(max = 120)
        @Pattern(regexp = "(?=.*\\p{IsLatin})[\\p{IsLatin} '’-]+", message = "El nombre solo puede tener letras, espacios, apóstrofe y guion")
        String nombre,

        @NotBlank
        @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos")
        String dni,

        @NotBlank
        @Pattern(regexp = "^(?=(?:\\D*\\d){8,})\\+?[0-9 ()-]{8,30}$", message = "El WhatsApp no es válido")
        String whatsapp,

        @NotBlank
        @Pattern(regexp = "\\d{22}", message = "El CBU debe tener 22 dígitos")
        String cbu,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9.-]{6,20}$", message = "El alias debe tener de 6 a 20 caracteres: letras, números, punto o guion, sin espacios")
        String alias,

        @NotBlank @Size(max = 120)
        @Pattern(regexp = "(?=.*\\p{IsLatin})[\\p{IsLatin} '’-]+", message = "El titular solo puede tener letras, espacios, apóstrofe y guion")
        String titularCuenta

) {}
