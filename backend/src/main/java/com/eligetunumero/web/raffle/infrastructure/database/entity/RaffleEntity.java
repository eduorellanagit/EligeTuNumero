package com.eligetunumero.web.raffle.infrastructure.database.entity;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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

@Entity
@Table(name = "rifas")
@Getter
@Setter
@NoArgsConstructor
@ToString(of = {"id", "titulo", "estado", "totalNumeros"})
public class RaffleEntity {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @NotBlank
    @Column(nullable = false, length = 45)
    private String titulo;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String descripcion;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String reglas;

    @OneToMany(mappedBy = "raffle", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "orden")
    @Size(min = Raffle.MIN_PREMIOS, max = Raffle.MAX_PREMIOS)
    private List<PrizeEntity> premios = new ArrayList<>();

    @Positive
    @Column(name = "total_numeros", nullable = false)
    private int totalNumeros;

    @Positive
    @Column(name = "precio_por_numero", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPorNumero;

    @Positive
    @Column(name = "maximo_por_compra", nullable = false)
    private int maximoPorCompra;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RaffleStatus estado;

    @NotNull
    @Column(name = "expira_en", nullable = false)
    private Instant expiraEn;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @OneToMany(mappedBy = "raffle", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<RaffleNumberEntity> numeros = new ArrayList<>();

    // ---

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RaffleEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
