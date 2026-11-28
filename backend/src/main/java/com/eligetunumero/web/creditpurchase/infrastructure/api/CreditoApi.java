package com.eligetunumero.web.creditpurchase.infrastructure.api;

import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.CompraCreditosResponseDto;
import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.ComprarCreditosDto;
import org.springframework.http.ResponseEntity;

public interface CreditoApi {

    ResponseEntity<CompraCreditosResponseDto> compraCredito (String authorization, ComprarCreditosDto body);
    ResponseEntity<Void> webhook (String xSignature, String xRequestId, String dataId, String type);

}
