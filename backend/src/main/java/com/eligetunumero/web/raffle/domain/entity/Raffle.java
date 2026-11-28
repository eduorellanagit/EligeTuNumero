package com.eligetunumero.web.raffle.domain.entity;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.user.domain.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Raffle {

    public static final int MIN_PREMIOS = 3;
    public static final int MAX_PREMIOS = 9;
    public static final int COSTO_EN_CREDITOS = 1;

    public static final List<Integer> TOTALES_PERMITIDOS = List.of(30, 60, 100);
    public static final List<Integer> MAXIMOS_POR_COMPRA_PERMITIDOS = List.of(1, 3, 5);
    public static final List<Integer> DIAS_VIGENCIA_PERMITIDOS = List.of(20, 25, 30);

    private Long id;
    private User owner;
    private String titulo;
    private String descripcion;
    private String reglas;

    @Builder.Default
    private List<Prize> premios = new ArrayList<>();

    private int totalNumeros;
    private BigDecimal precioPorNumero;
    private int maximoPorCompra;

    @Builder.Default
    private RaffleStatus estado = RaffleStatus.ACTIVA;

    private Instant expiraEn;
    private Instant creadoEn;

    @Builder.Default
    private List<RaffleNumber> numeros = new ArrayList<>();

    // --- Días que le quedan a la rifa, es 0 si ya venció.

    public long diasRestantes() {
        if (expiraEn == null) { return 0; }
        return Math.max(0, ChronoUnit.DAYS.between(Instant.now(), expiraEn));
    }

    // ---

    public record NuevoPremio (

            @NotBlank
            @Size(max = 40, min = 10, message = "El titulo deber tener entre 10 y 40 letras")
            @Pattern(regexp = "^\\S[^\\r\\n]*\\S$", message = "El título no puede empezar ni terminar con espacios ni tener saltos de línea")
            String titulo,

            @NotBlank
            @Size(max = 150, min = 30, message = "La descripcion debe tener entre 30 y 150 letras")
            @Pattern(regexp = "(?s)^\\S.*\\S$", message = "No puede empezar ni terminar con espacios")
            String descripcion,

            @Size(max = 500) String imagenUrl

    ) {}

}
