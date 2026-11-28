package com.eligetunumero.web.creditpurchase.infrastructure.api;

import com.eligetunumero.web.common.mediator.Mediator;
import com.eligetunumero.web.creditpurchase.application.command.CompraCredito.CompraCreditoRequest;
import com.eligetunumero.web.creditpurchase.application.command.CompraCredito.CompraCreditoResponse;
import com.eligetunumero.web.creditpurchase.application.command.webhookCredito.WebhookCreditoRequest;
import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.CompraCreditosResponseDto;
import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.ComprarCreditosDto;
import com.eligetunumero.web.creditpurchase.infrastructure.api.mapper.CreditoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/creditos")
@RequiredArgsConstructor
@Slf4j
public class CreditoController implements CreditoApi {

    private final Mediator mediator;
    private final CreditoMapper creditoMapper;


    @PostMapping("/comprar")
    public ResponseEntity<CompraCreditosResponseDto> compraCredito (
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ComprarCreditosDto body
    ) {

        log.info("Comprando un plan de creditos");

        CompraCreditoRequest request = creditoMapper.mapToCompraCreditoRequest(authorization, body);
        CompraCreditoResponse response = mediator.dispatch(request);
        CompraCreditosResponseDto  responseDto = creditoMapper.mapToCompraCreditosResponseDto(response);

        log.info("Comprado un plan de creditos");

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }


    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook (

            @RequestHeader("x-signature") String xSignature,
            @RequestHeader("x-request-id") String xRequestId,
            @RequestParam("data.id") String dataId,
            @RequestParam(value = "type", required = false) String type

    ) {

        if (!"order".equals(type)) {
            return ResponseEntity.ok().build();
        }

        log.info("Comprobando la compra del plan de creditos");

        mediator.dispatch(new WebhookCreditoRequest(dataId, xRequestId, xSignature));

        log.info("Comprobado la compra del plan de creditos");

        return ResponseEntity.ok().build();

    }

}
