package com.eligetunumero.web.user.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.AuthProvider;

public record UsuarioResponseDto(

        String nombre,
        String email,
        String slug,
        AuthProvider authProvider,
        String dni,
        String whatsapp,
        String cbu,
        String alias,
        String titularCuenta,
        boolean perfilCompleto,
        int creditos

) {}
