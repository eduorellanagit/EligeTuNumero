package com.eligetunumero.web.reservation.infrastructure.api.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public record CrearReservaDto (

        @NotEmpty
        List<@Positive Integer> numeros,

        @NotBlank @Size(min = 1, max = 120)
        @Pattern(regexp = "(?=.*\\p{IsLatin})[\\p{IsLatin} '’-]+", message = "El nombre solo puede tener letras, espacios, apóstrofe y guion")
        String nombre,

        @NotBlank @Size(min = 1, max = 120)
        @Pattern(regexp = "(?=.*\\p{IsLatin})[\\p{IsLatin} '’-]+", message = "El apellido solo puede tener letras, espacios, apóstrofe y guion")
        String apellido,

        @NotBlank
        @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos")
        String dni,

        @NotBlank
        @Pattern(regexp = "^(?=(?:\\D*\\d){8,})\\+?[0-9 ()-]{8,30}$", message = "El WhatsApp no es válido")
        String whatsapp,

        @NotBlank @Size(max = 100)
        @Pattern(regexp = "^[\\p{L}0-9 .,#°/'’-]+$", message = "El domicilio tiene caracteres no permitidos")
        String direccion

) {}
