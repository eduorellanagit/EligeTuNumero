package com.eligetunumero.web.creditpurchase.application.command.CompraCredito;

import com.eligetunumero.web.creditpurchase.domain.entity.CreditPurchase;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompraCreditoResponse {

    private CreditPurchase creditPurchase;
    private String checkoutUrl;

}
