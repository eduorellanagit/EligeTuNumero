package com.eligetunumero.web.creditpurchase.application.command.webhookCredito;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WebhookCreditoRequest implements Request<Void> {

    private String dataId;
    private String xRequestId;
    private String xSignature;

}
