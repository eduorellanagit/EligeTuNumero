package com.eligetunumero.web.user.application.command.desactivar;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DesactivarRequest implements Request<Void> {
    private String token;
}
