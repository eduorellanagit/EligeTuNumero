package com.eligetunumero.web.creditpurchase.infrastructure.api.mapper;

import com.eligetunumero.web.creditpurchase.application.command.CompraCredito.CompraCreditoRequest;
import com.eligetunumero.web.creditpurchase.application.command.CompraCredito.CompraCreditoResponse;
import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.CompraCreditosResponseDto;
import com.eligetunumero.web.creditpurchase.infrastructure.api.dto.ComprarCreditosDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CreditoMapper {

    CompraCreditoRequest mapToCompraCreditoRequest(String token, ComprarCreditosDto body);

    @Mapping(target = "id", source = "creditPurchase.id")
    @Mapping(target = "plan", source = "creditPurchase.plan")
    @Mapping(target = "monto", source = "creditPurchase.monto")
    @Mapping(target = "estado", source = "creditPurchase.estado")
    CompraCreditosResponseDto mapToCompraCreditosResponseDto(CompraCreditoResponse response);

}
