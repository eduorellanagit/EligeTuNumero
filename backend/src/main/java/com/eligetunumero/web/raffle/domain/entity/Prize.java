package com.eligetunumero.web.raffle.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Prize {

    private UUID id;

    @Setter
    private Raffle raffle;
    @Setter
    private String titulo;
    @Setter
    private String descripcion;
    @Setter
    private String imagenUrl;

}
