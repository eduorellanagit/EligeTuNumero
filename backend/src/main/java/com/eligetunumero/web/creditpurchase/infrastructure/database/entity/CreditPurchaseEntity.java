package com.eligetunumero.web.creditpurchase.infrastructure.database.entity;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "compras_credito")
@Getter
@Setter
@NoArgsConstructor
@ToString(of = {"id", "plan", "estado"})
public class CreditPurchaseEntity {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UserEntity usuario;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CreditPlan plan;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CreditPurchaseStatus estado = CreditPurchaseStatus.PENDIENTE;

    /** Id de pago que devuelve el proveedor (p. ej. Mercado Pago), para conciliar el webhook. */
    // CAMBIO: unique = true. El webhook busca la compra por este valor (findByReferenciaPago, que devuelve uno solo);
    // si hubiera dos iguales fallaría. Los PENDIENTE sin orden aún (null) no cuentan como repetidos.
    @Column(name = "referencia_pago", length = 120, unique = true)
    private String referenciaPago;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "confirmado_en")
    private Instant confirmadoEn;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CreditPurchaseEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
