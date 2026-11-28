package com.eligetunumero.web.user.domain.entity;

import com.eligetunumero.web.common.enums.AuthProvider;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Long id;
    @Setter
    private String nombre;
    private String email;
    private String slug;
    private AuthProvider authProvider;
    private String providerId;
    @Setter
    private String dni;
    @Setter
    private String whatsapp;
    @Setter
    private String nombreBanco;
    @Setter
    private String cbu;
    @Setter
    private String alias;
    @Setter
    private String titularCuenta;
    private int creditos;
    private UserStatus estado;
    private Instant creadoEn;
    private List<Raffle> rifas;

}

