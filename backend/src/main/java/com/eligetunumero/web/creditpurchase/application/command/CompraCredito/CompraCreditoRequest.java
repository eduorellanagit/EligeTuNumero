package com.eligetunumero.web.creditpurchase.application.command.CompraCredito;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompraCreditoRequest implements Request<CompraCreditoResponse> {

    private String token;
    private String planId;

}
