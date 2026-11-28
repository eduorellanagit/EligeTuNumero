package com.eligetunumero.web.raffle.application.command.cerrarRifa;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CerrarRifaRequest implements Request<Void> {

    private String token;
    private Long idRifa;

}
