package com.eligetunumero.web.creditpurchase.infrastructure.database.mapper;

import com.eligetunumero.web.creditpurchase.domain.entity.CreditPurchase;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CreditoEntityMapper {

    @Mapping(target = "usuario", ignore = true)
    CreditPurchaseEntity mapToCreditPurchaseEntity (CreditPurchase creditPurchase);

    @Mapping(target = "usuario", ignore = true)
    CreditPurchase mapToCreditPurchase (CreditPurchaseEntity creditPurchaseEntity);

}
