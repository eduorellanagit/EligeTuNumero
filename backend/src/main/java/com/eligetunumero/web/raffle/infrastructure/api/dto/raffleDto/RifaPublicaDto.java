package com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.raffle.infrastructure.api.dto.prizeDto.PrizeResponseDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleNumberDto.RaffleNumberResponseDto;

import java.math.BigDecimal;
import java.util.List;

public record RifaPublicaDto (

        Long id,
        String titulo,
        String descripcion,
        String reglas,

        OrganizadorPublicoResponse organizador,
        DatosBancariosResponse datosBancarios,

        int totalNumeros,
        BigDecimal precioPorNumero,
        int maximoPorCompra,
        long diasRestantes,

        RaffleStatus estado,

        List<PrizeResponseDto> premios,
        List<RaffleNumberResponseDto> numeros

) {

    public record OrganizadorPublicoResponse (

            Long id,
            String nombre,
            String dni,
            String whatsapp

    ) {}

    public record DatosBancariosResponse (

            String bancoNombre,
            String nombreTitular,
            String cbu,
            String alias

    ) {}

}

