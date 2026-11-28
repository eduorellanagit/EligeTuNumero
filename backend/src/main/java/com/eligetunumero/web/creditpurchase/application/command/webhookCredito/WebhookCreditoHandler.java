package com.eligetunumero.web.creditpurchase.application.command.webhookCredito;

import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.creditpurchase.domain.exception.InvalidPaymentSignature;
import com.eligetunumero.web.creditpurchase.domain.port.CreditPurchaseRepository;
import com.eligetunumero.web.creditpurchase.domain.port.PasarelaPago;
import com.eligetunumero.web.creditpurchase.domain.service.CreditPurchaseService;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookCreditoHandler implements RequestHandler<WebhookCreditoRequest, Void> {

    private final CreditPurchaseRepository creditPurchaseRepository;
    private final PasarelaPago pasarelaPago;
    private final CreditPurchaseService creditPurchaseService;

    @Transactional
    @Override
    public Void handle(WebhookCreditoRequest request) {

        if (!pasarelaPago.firmaValida (
                request.getXSignature(), request.getXRequestId(), request.getDataId() )
        ) { throw new InvalidPaymentSignature(); }

        PasarelaPago.OrdenConsultada consultadaDto = pasarelaPago.consultarOrden(request.getDataId());

        CreditPurchaseEntity compraProcesando = creditPurchaseRepository
                .findByReferenciaPago(consultadaDto.orderId()).orElseThrow (
                        () -> new EntityNotFound("CreditPurchase", consultadaDto.orderId())
                );

        if (compraProcesando.getEstado() != CreditPurchaseStatus.PENDIENTE) return null;

        if (consultadaDto.estaAprobada()) {
            if (consultadaDto.totalAmount() == null ||  consultadaDto.totalAmount()
                    .compareTo(compraProcesando.getMonto()) != 0) {

                log.error("Monto distinto al esperado en la orden {}: cobrado {} / esperado {}",
                        consultadaDto.orderId(), consultadaDto.totalAmount(), compraProcesando.getMonto());

                return null;
            }

            creditPurchaseService.aprobarPago(compraProcesando);

        } else if (consultadaDto.estaRechazada()) {
            creditPurchaseService.rechazarPago(compraProcesando);
        }

        return null;
    }

    @Override
    public Class<WebhookCreditoRequest> getRequestType() {
        return WebhookCreditoRequest.class;
    }
}
