package com.eligetunumero.web.user.infrastructure.database.entity;

import com.eligetunumero.web.common.enums.AuthProvider;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
        name = "usuarios",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_usuario_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_usuario_slug", columnNames = "slug"),
                @UniqueConstraint(name = "uk_usuario_provider", columnNames = {"auth_provider", "provider_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@ToString(of = {"id", "nombre", "slug", "creditos"})
public class UserEntity {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String nombre;

    @NotBlank
    @Email
    @Column(nullable = false, length = 160)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 140)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider", nullable = false, length = 20)
    private AuthProvider authProvider;

    @NotBlank
    @Column(name = "provider_id", nullable = false, length = 120)
    private String providerId;

    @Column(length = 20)
    private String dni;

    @Column(length = 30)
    private String whatsapp;

    @Column(length = 20)
    private String nombreBanco;

    @Column(length = 30)
    private String cbu;

    @Column(length = 60)
    private String alias;

    @Column(name = "titular_cuenta", length = 120)
    private String titularCuenta;

    @PositiveOrZero
    @Column(nullable = false)
    private int creditos;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'ACTIVO'")
    @Column(nullable = false, length = 20)
    private UserStatus estado = UserStatus.ACTIVO;

    @CreationTimestamp
    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RaffleEntity> rifas = new ArrayList<>();

}

