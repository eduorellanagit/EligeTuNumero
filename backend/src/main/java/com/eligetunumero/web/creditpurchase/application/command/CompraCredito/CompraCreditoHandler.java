package com.eligetunumero.web.creditpurchase.application.command.CompraCredito;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.creditpurchase.domain.entity.CreditPurchase;
import com.eligetunumero.web.creditpurchase.domain.port.CreditPurchaseRepository;
import com.eligetunumero.web.creditpurchase.domain.port.PasarelaPago;
import com.eligetunumero.web.creditpurchase.domain.service.CreditPurchaseService;
import com.eligetunumero.web.creditpurchase.domain.service.ResolverPlanService;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import com.eligetunumero.web.creditpurchase.infrastructure.database.mapper.CreditoEntityMapper;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CompraCreditoHandler implements RequestHandler<CompraCreditoRequest, CompraCreditoResponse> {

    private final CreditPurchaseRepository creditPurchaseRepository;
    private final PasarelaPago pasarelaPago;
    private final CreditPurchaseService creditPurchaseService;
    private final CreditoEntityMapper creditoEntityMapper;
    private final UserService userService;
    private final ResolverPlanService resolverPlanService;

    @Transactional
    @Override
    public CompraCreditoResponse handle(CompraCreditoRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());
        CreditPlan creditPlan = resolverPlanService.resolverPlan(request.getPlanId());

        CreditPurchaseEntity compra = creditPurchaseRepository.save(
                creditPurchaseService.crearCreditPurchaseEntity(userEntity, creditPlan, null)
        );

        PasarelaPago.OrdenCreada ordenCreadaDto = pasarelaPago
                .crearOrden(compra.getId(), creditPlan, userEntity.getEmail());

        compra.setReferenciaPago(ordenCreadaDto.orderId());

        CreditPurchase creditPurchase = creditoEntityMapper.mapToCreditPurchase(compra);

        return new CompraCreditoResponse(creditPurchase, ordenCreadaDto.checkoutUrl());
    }

    @Override
    public Class<CompraCreditoRequest> getRequestType() {
        return CompraCreditoRequest.class;
    }
}
