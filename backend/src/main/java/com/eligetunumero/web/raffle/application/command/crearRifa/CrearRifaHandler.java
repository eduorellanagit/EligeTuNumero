package com.eligetunumero.web.raffle.application.command.crearRifa;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.raffle.domain.entity.Prize;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.entity.RaffleNumber;
import com.eligetunumero.web.raffle.domain.exception.InvalidPrizeImage;
import com.eligetunumero.web.raffle.domain.exception.InvalidRaffleParameter;
import com.eligetunumero.web.raffle.domain.port.AlmacenamientoR2;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.infrastructure.api.mapper.RaffleMapper;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.mapper.RaffleEntityMapper;
import com.eligetunumero.web.user.domain.entity.User;
import com.eligetunumero.web.user.domain.exception.InsufficientCredits;
import com.eligetunumero.web.user.domain.exception.UserProfileIncomplete;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import com.eligetunumero.web.user.infrastructure.database.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class CrearRifaHandler implements RequestHandler<CrearRifaRequest, CrearRifaResponse> {

    private final UserService userService;
    private final RaffleRepository raffleRepository;
    private final RaffleMapper raffleMapper;
    private final RaffleEntityMapper raffleEntityMapper;
    private final UserEntityMapper userEntityMapper;
    private final UserRepository userRepository;
    private final AlmacenamientoR2 almacenamientoR2;

    @Transactional
    @Override
    public CrearRifaResponse handle(CrearRifaRequest request) {

        if (!Raffle.TOTALES_PERMITIDOS.contains(request.getTotalNumeros())) {
            throw new InvalidRaffleParameter(request.getTotalNumeros(), "30, 60 o 100");
        }
        if (!Raffle.MAXIMOS_POR_COMPRA_PERMITIDOS.contains(request.getMaximoPorCompra())) {
            throw new InvalidRaffleParameter(request.getMaximoPorCompra(), "1, 3 o 5");
        }
        if (!Raffle.DIAS_VIGENCIA_PERMITIDOS.contains(request.getDiasVigencia())) {
            throw new InvalidRaffleParameter(request.getDiasVigencia(), "20, 25 o 30 días");
        }

        UserEntity userEntity = userService.findUserByToken(request.getToken());
        User user = userEntityMapper.mapToUser(userEntity);

        if (!UserService.isPerfilCompleto(user)) {
            throw new UserProfileIncomplete(user.getId());
        }

        request.getPremios().forEach(premio -> {
            String url = premio.imagenUrl();
            if (url != null && !url.isBlank() && !almacenamientoR2.esUrlPropia(url)) {
                throw new InvalidPrizeImage(url);
            }
        });

        if (userRepository.descontarCreditos(user.getId(), Raffle.COSTO_EN_CREDITOS) == 0) {
            throw new InsufficientCredits(user.getId());
        }

        List<Prize> prizeList = raffleMapper.mapToPrizeList(request.getPremios());

        List<RaffleNumber> numeros = IntStream.rangeClosed(1, request.getTotalNumeros())
                .mapToObj(n -> RaffleNumber.builder().numero(n).build())
                .toList();

        Raffle raffle = Raffle
                .builder()
                .owner(user)
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .reglas(request.getReglas())
                .premios(prizeList)
                .numeros(numeros)
                .totalNumeros(request.getTotalNumeros())
                .precioPorNumero(request.getPrecioPorNumero())
                .maximoPorCompra(request.getMaximoPorCompra())
                .expiraEn(Instant.now().plus(request.getDiasVigencia(), ChronoUnit.DAYS))
                .creadoEn(Instant.now())
                .build();

        RaffleEntity raffleEntity = raffleEntityMapper.mapToRaffleEntity(raffle);

        raffleEntity.setOwner(userEntity);

        raffleRepository.save(raffleEntity); // creeria que ya no hace falta

        String newSlug = user.getSlug() + "/" + raffleEntity.getId();

        return new CrearRifaResponse(newSlug);
    }

    @Override
    public Class<CrearRifaRequest> getRequestType() {
        return CrearRifaRequest.class;
    }
}
