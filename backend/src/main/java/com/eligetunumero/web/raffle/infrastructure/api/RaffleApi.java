package com.eligetunumero.web.raffle.infrastructure.api;

import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.ArchivoSubidoDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.CrearRifaDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaPublicaDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaResumenDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface RaffleApi {

    ResponseEntity<String> crearRifa (String authorization, CrearRifaDto body);
    ResponseEntity<List<RifaResumenDto>> misRifas (String authorization);
    ResponseEntity<RifaPublicaDto> verRifaPublica (String ownerSlug, Long rifaId);

    ResponseEntity<Void> cerrarRifa (String authorization, Long idRifa);

    ResponseEntity<ArchivoSubidoDto> devolverLinkPremio (String authorization, MultipartFile archivo);


}
