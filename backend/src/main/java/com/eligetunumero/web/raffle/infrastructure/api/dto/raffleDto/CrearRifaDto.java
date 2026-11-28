package com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto;

import com.eligetunumero.web.raffle.domain.entity.Raffle;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CrearRifaDto (

        @NotBlank
        @Size(max = 45, min = 15, message = "El titulo no puede ser mayor a 45 o menos a 15")
        @Pattern(regexp = "^\\S[^\\r\\n]*\\S$", message = "El título no puede empezar ni terminar con espacios ni tener saltos de línea")
        String titulo,

        @NotBlank
        @Size(max = 200, min = 50, message = "La descripcion no  puede ser menor a 50 y mayor a 200")
        @Pattern(regexp = "(?s)^\\S.*\\S$", message = "No puede empezar ni terminar con espacios")
        String descripcion,

        @NotBlank
        @Size(max = 1000, min = 50, message = "La reglas no  puede ser menor a 50 y mayor a 1000")
        @Pattern(regexp = "(?s)^\\S.*\\S$", message = "No puede empezar ni terminar con espacios")
        String reglas,

        @NotNull @Valid
        @Size(min = Raffle.MIN_PREMIOS, max = Raffle.MAX_PREMIOS)
        List<Raffle.NuevoPremio> premios,

        @Positive
        int totalNumeros,

        @NotNull
        @Positive
        @Digits(integer = 10, fraction = 2)
        BigDecimal precioPorNumero,

        @Positive
        int maximoPorCompra,

        @Positive
        int diasVigencia



) {}