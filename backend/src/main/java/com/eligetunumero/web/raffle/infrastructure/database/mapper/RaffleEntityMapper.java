package com.eligetunumero.web.raffle.infrastructure.database.mapper;

import com.eligetunumero.web.raffle.domain.entity.Prize;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.entity.RaffleNumber;
import com.eligetunumero.web.raffle.infrastructure.database.entity.PrizeEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleNumberEntity;
import com.eligetunumero.web.user.infrastructure.database.mapper.UserEntityMapper;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = UserEntityMapper.class
)
public interface RaffleEntityMapper {

    // --- Raffle Entity

    RaffleEntity mapToRaffleEntity(Raffle raffle);
    Raffle mapToRaffle(RaffleEntity raffleEntity);

    // --- Prize entity

    @Mapping(target = "raffle", ignore = true)
    PrizeEntity toPrizeEntity(Prize prize);

    @Mapping(target = "raffle", ignore = true)
    Prize toPrize(PrizeEntity prizeEntity);

    // --- Raffle Number Entity

    @Mapping(target = "raffle", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    RaffleNumberEntity toRaffleNumberEntity(RaffleNumber raffleNumber);

    @Mapping(target = "raffle", ignore = true)
    @Mapping(target = "reservation", ignore = true)
    RaffleNumber toRaffleNumber(RaffleNumberEntity raffleNumberEntity);

    // --- Cada premio y cada número deben apuntar a su rifa: de ahí sale rifa_id en la BD

    @AfterMapping
    default void enlazarHijos(@MappingTarget RaffleEntity rifa) {
        rifa.getPremios().forEach(premio -> premio.setRaffle(rifa));
        rifa.getNumeros().forEach(numero -> numero.setRaffle(rifa));
    }
}
