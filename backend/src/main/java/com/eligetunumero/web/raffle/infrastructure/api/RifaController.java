package com.eligetunumero.web.raffle.infrastructure.api;

import com.eligetunumero.web.common.mediator.Mediator;
import com.eligetunumero.web.raffle.application.command.cerrarRifa.CerrarRifaRequest;
import com.eligetunumero.web.raffle.application.command.crearRifa.CrearRifaRequest;
import com.eligetunumero.web.raffle.application.command.crearRifa.CrearRifaResponse;
import com.eligetunumero.web.raffle.application.command.subirImagenPremio.SubirImagenPremioRequest;
import com.eligetunumero.web.raffle.application.command.subirImagenPremio.SubirImagenPremioResponse;
import com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser.GetAllRaffleRequest;
import com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser.GetAllRaffleResponse;
import com.eligetunumero.web.raffle.application.query.getByOwnerSlugAndSlug.GetByOwnerSlugEtcRequest;
import com.eligetunumero.web.raffle.application.query.getByOwnerSlugAndSlug.GetByOwnerSlugEtcResponse;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.ArchivoSubidoDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.CrearRifaDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaPublicaDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaResumenDto;
import com.eligetunumero.web.raffle.infrastructure.api.mapper.RaffleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rifas")
@RequiredArgsConstructor
@Slf4j
public class RifaController implements RaffleApi {

    private final Mediator mediator;
    private final RaffleMapper raffleMapper;


    // --- Crear Rifa
    
     @PostMapping("")
     @Transactional
     public ResponseEntity<String> crearRifa (

             @RequestHeader("Authorization") String authorization,
             @Valid @RequestBody CrearRifaDto body

     ) {

         log.info("Creando rifa");

         CrearRifaResponse response = mediator.dispatch(new CrearRifaRequest(
                 authorization,
                 body.titulo(),
                 body.descripcion(),
                 body.reglas(),
                 body.premios(),
                 body.totalNumeros(),
                 body.precioPorNumero(),
                 body.maximoPorCompra(),
                 body.diasVigencia()
         ));

         log.info("Rifa creada");

         return ResponseEntity.status(HttpStatus.CREATED).body(response.getSlugOwnerAndRaffle());
    }


    // --- Ver rifas del usuario

    @GetMapping("/me")
    @Transactional
    public ResponseEntity<List<RifaResumenDto>> misRifas (
            @RequestHeader("Authorization") String authorization
    ) {
         log.info("Obteniendo mis rifas por token");

         GetAllRaffleResponse response = mediator.dispatch(new GetAllRaffleRequest(authorization));
         List<RifaResumenDto> rifaResumenDtoList = raffleMapper.mapToListRifaResumenDto(response);

         log.info("Obtenido mis rifas por token");

         return ResponseEntity.ok(rifaResumenDtoList);
    }


    // --- Obtener rifa publica por slug de user y slug de rifa

    @GetMapping("/{ownerSlug}/{rifaId}")
    @Transactional
    public ResponseEntity<RifaPublicaDto> verRifaPublica (

            @PathVariable String ownerSlug,
            @PathVariable("rifaId") Long rifaId

    ) {

         log.info("Obteniendo la rifa publica por user slug y rifa id");

         GetByOwnerSlugEtcResponse response = mediator
                 .dispatch(new GetByOwnerSlugEtcRequest(ownerSlug, rifaId));

         log.info("Obtenido la rifa publica por user slug");

         return ResponseEntity.ok(response.getRifaPublicaDto());
    }


    // --- Cerrar rifa con el id de la rifa

    @PostMapping("/{idRifa}/cerrar")
    public ResponseEntity<Void> cerrarRifa (

            @RequestHeader("Authorization") String authorization,
            @PathVariable("idRifa") Long idRifa

    ) {

         log.info("Cerrando rifa por slug");

         mediator.dispatch(new CerrarRifaRequest(authorization, idRifa));

         log.info("Rifa cerrada");

         return ResponseEntity.ok().build();
    }


    // --- Para las imagenes del premio

    @PostMapping(value = "/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ArchivoSubidoDto> devolverLinkPremio(

            @RequestHeader("Authorization") String authorization,
            @RequestParam("archivo") MultipartFile archivo

    ) {

        log.info("Subiendo imagen de premio");

        SubirImagenPremioResponse response = mediator
                .dispatch(new SubirImagenPremioRequest(authorization, archivo));

        log.info("Imagen de premio subida");

        return ResponseEntity.status(HttpStatus.CREATED).body(new ArchivoSubidoDto(response.getUrl()));
    }

}
