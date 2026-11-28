package com.eligetunumero.web.requests.application.command.devolucionRequests;

import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.creditpurchase.domain.port.CreditPurchaseRepository;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import com.eligetunumero.web.requests.domain.entity.Requests;
import com.eligetunumero.web.requests.domain.exception.NoRefundablePayments;
import com.eligetunumero.web.requests.domain.exception.TextTooLong;
import com.eligetunumero.web.requests.domain.repository.RequestsRepository;
import com.eligetunumero.web.requests.infrastructure.api.dto.DevolucionResponseDto;
import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import com.eligetunumero.web.requests.infrastructure.database.mapper.RequestsEntityMapper;
import com.eligetunumero.web.user.domain.exception.InsufficientCredits;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DevolucionHandler implements RequestHandler<DevolucionRequest, DevolucionResponse> {

    private final UserService userService;
    private final UserRepository userRepository;
    private final CreditPurchaseRepository creditPurchaseRepository;
    private final RequestsEntityMapper requestsEntityMapper;
    private final RequestsRepository requestsRepository;

    final int longitudMaxima = 1000;

    @Transactional
    @Override
    public DevolucionResponse handle(DevolucionRequest request) {

        Instant timeLimit = Instant.now().minus(10, ChronoUnit.DAYS);
        UserEntity userEntity = userService.findUserByToken(request.getToken());

        List<CreditPurchaseEntity> compras =
                creditPurchaseRepository.findAllByUsuario_IdOrderByCreadoEnDesc(userEntity.getId())
                        .stream()
                        .filter(c -> c.getEstado().equals(CreditPurchaseStatus.APROBADA))
                        .filter(c -> c.getConfirmadoEn().isAfter(timeLimit))
                        .toList();

        if (compras.isEmpty()) {
            throw new NoRefundablePayments();
        }

        int cantidadCreditos = compras.stream()
                .mapToInt(c -> c.getPlan().getRifasIncluidas())
                .sum();

        BigDecimal cantidadTotal = compras.stream()
                .map(CreditPurchaseEntity::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String description = "Referencias: " + compras.stream()
                .map(CreditPurchaseEntity::getReferenciaPago)
                .collect(Collectors.joining(" "));

        if (description.length() > longitudMaxima) {
            throw new TextTooLong(longitudMaxima);
        }

        if (userRepository.descontarCreditos(userEntity.getId(), cantidadCreditos) == 0) {
            throw new InsufficientCredits(userEntity.getId());
        }

        compras.forEach(
                c -> c.setEstado(CreditPurchaseStatus.DEVUELTA)
        );

        RequestsEntity requestsEntity = new RequestsEntity();
        requestsEntity.setUserId(userEntity.getId());
        requestsEntity.setRequestsType(RequestsType.DEVOLUCION);
        requestsEntity.setDescription(description);
        requestsEntity.setRequestsStatus(RequestsStatus.RECIBIDA);
        requestsEntity.setCreadoEn(Instant.now());
        requestsRepository.save(requestsEntity);

        Requests requests = requestsEntityMapper.mapToRequests(requestsEntity);

        return new DevolucionResponse(new DevolucionResponseDto(
                requests.getCodigo(),
                cantidadCreditos,
                cantidadTotal,
                RequestsStatus.RECIBIDA,
                requestsEntity.getCreadoEn()
        ));
    }

    @Override
    public Class<DevolucionRequest> getRequestType() {
        return DevolucionRequest.class;
    }
}
