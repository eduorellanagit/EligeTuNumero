package com.eligetunumero.web.user.application.command.update;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ActualizarPerfilRequest implements Request<ActualizarPerfilResponse> {

    private String token;

    private String nombre;
    private String dni;
    private String whatsapp;
    private String cbu;
    private String alias;
    private String titularCuenta;

}
