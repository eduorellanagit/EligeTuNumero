package com.eligetunumero.web.raffle.infrastructure.api.mapper;

import com.eligetunumero.web.common.enums.NumberStatus;
import com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser.GetAllRaffleResponse;
import com.eligetunumero.web.raffle.domain.entity.Prize;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.entity.RaffleNumber;
import com.eligetunumero.web.raffle.infrastructure.api.dto.prizeDto.PrizeResponseDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleNumberDto.RaffleNumberResponseDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaResumenDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RaffleMapper {

    default List<RifaResumenDto> mapToListRifaResumenDto (GetAllRaffleResponse getAllRaffleResponse) {
        return getAllRaffleResponse.getRaffles()
                .stream()
                .map(raffle -> new RifaResumenDto (

                        raffle.getId(),
                        raffle.getTitulo(),
                        raffle.getEstado(),
                        raffle.getTotalNumeros(),
                        (int) raffle.getNumeros().stream()
                                .filter(numero -> numero.getEstado() == NumberStatus.PAGADO)
                                .count(),
                        raffle.diasRestantes()

                )).toList();
    }

    List<PrizeResponseDto> mapToListPrizeResponseDto (List<Prize> prizes);
    List<RaffleNumberResponseDto> mapToListRaffleNumberDto(List<RaffleNumber> raffleNumbers);

    List<Prize> mapToPrizeList(List<Raffle.NuevoPremio> nuevoPremioList);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "raffle", ignore = true)
    Prize mapToPrize (Raffle.NuevoPremio nuevoPremio);

}
