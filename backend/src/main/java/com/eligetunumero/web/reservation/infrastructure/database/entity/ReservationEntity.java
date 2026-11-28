package com.eligetunumero.web.reservation.infrastructure.database.entity;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleNumberEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "reservas")
@Getter
@Setter
@NoArgsConstructor
@ToString(of = {"id", "compradorNombre", "compradorApellido", "estado", "monto"})
public class ReservationEntity {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rifa_id", nullable = false)
    private RaffleEntity raffle;

    @OneToMany(mappedBy = "reservation")
    @OrderBy("numero ASC")
    private List<RaffleNumberEntity> numeros = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "reserva_numeros", joinColumns = @JoinColumn(name = "reserva_id"))
    @Column(name = "numero", nullable = false)
    private List<Integer> numerosSolicitados = new ArrayList<>();

    @NotBlank
    @Column(name = "comprador_nombre", nullable = false, length = 120)
    private String compradorNombre;

    @NotBlank
    @Column(name = "comprador_apellido", nullable = false, length = 120)
    private String compradorApellido;

    @NotBlank
    @Column(name = "comprador_dni", nullable = false, length = 20)
    private String compradorDni;

    @NotBlank
    @Column(name = "comprador_whatsapp", nullable = false, length = 30)
    private String compradorWhatsapp;

    @NotBlank
    @Column(name = "comprador_direccion", nullable = false, length = 200)
    private String compradorDireccion;

    @NotBlank
    @Column(name = "comprobante_url", nullable = false, length = 500)
    private String comprobanteUrl;

    @Positive
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus estado = ReservationStatus.PENDIENTE;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "revisado_en")
    private Instant revisadoEn;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ReservationEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
