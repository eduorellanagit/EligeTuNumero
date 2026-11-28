package com.eligetunumero.web.raffle.application.query.getByOwnerSlugAndSlug;

import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaPublicaDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class GetByOwnerSlugEtcResponse {
    private RifaPublicaDto rifaPublicaDto;
}
