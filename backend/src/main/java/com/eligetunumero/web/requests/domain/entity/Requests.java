package com.eligetunumero.web.requests.domain.entity;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;
import lombok.*;

import java.time.Instant;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Requests {

    private Long id;
    private Long userId;

    @Setter
    private RequestsType requestsType;

    @Setter
    @Builder.Default
    private RequestsStatus requestsStatus = RequestsStatus.RECIBIDA;
    private String description;

    @Builder.Default
    private Instant creadoEn = Instant.now();
    @Builder.Default
    private Instant actualizadoEn = null;


    public String getCodigo() {

        if (id == null || requestsType == null) {
            return null;
        }

        String prefijo = switch (requestsType) {
            case DEVOLUCION -> "DEV";
            case SOPORTE -> "SOP";
            case ERROR -> "ERR";
            case OTRO -> "OTR";
        };

        return String.format("%s-%06d", prefijo, id);

    }

}
