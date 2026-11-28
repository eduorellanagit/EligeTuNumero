package com.eligetunumero.web.raffle.application.command.crearRifa;

import com.eligetunumero.web.common.mediator.Request;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class CrearRifaRequest implements Request<CrearRifaResponse> {

    private String token;

    private String titulo;
    private String descripcion;
    private String reglas;

    private List<Raffle.NuevoPremio> premios;

    private int totalNumeros;
    private BigDecimal precioPorNumero;
    private int maximoPorCompra;

    private int diasVigencia;

}
