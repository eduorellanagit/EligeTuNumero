package com.eligetunumero.web.requests.infrastructure.database.entity;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "solicitudes")
@Getter
@Setter
@NoArgsConstructor
@ToString(of = {"id", "userId", "description"})
public class RequestsEntity {

    @Setter(AccessLevel.NONE)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false, length = 20)
    private RequestsType requestsType;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false, length = 20)
    private RequestsStatus requestsStatus;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn;

    @Column(name = "actualizado_en")
    private Instant actualizadoEn;

}
