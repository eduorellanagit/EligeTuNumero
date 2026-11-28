package com.eligetunumero.web.reservation.application.command.crearReserva;

import com.eligetunumero.web.common.enums.NumberStatus;
import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.common.services.SubirImagenUseCase;
import com.eligetunumero.web.raffle.domain.exception.DuplicatedNumbers;
import com.eligetunumero.web.raffle.domain.exception.MaxNumbersPerPurchaseExceeded;
import com.eligetunumero.web.raffle.domain.exception.RaffleNotActive;
import com.eligetunumero.web.raffle.domain.exception.RaffleNumberNotAvailable;
import com.eligetunumero.web.raffle.domain.exception.RaffleNumbersNotFound;
import com.eligetunumero.web.raffle.domain.port.RaffleNumberRepository;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.domain.service.RaffleExpirationService;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleNumberEntity;
import com.eligetunumero.web.reservation.domain.exception.MaxReservationWithDni;
import com.eligetunumero.web.reservation.domain.exception.ReceiptRequired;
import com.eligetunumero.web.reservation.domain.port.ReservationRepository;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CrearReservaHandler implements RequestHandler<CrearReservaRequest, Void> {

    private final RaffleRepository raffleRepository;
    private final RaffleExpirationService raffleExpirationService;
    private final RaffleNumberRepository raffleNumberRepository;
    private final ReservationRepository reservationRepository;
    private final SubirImagenUseCase subirImagenUseCase;

    @Override
    public Void handle(CrearReservaRequest request) {

        RaffleEntity raffleEntity = raffleRepository.findById(request.getIdRifa())
                .orElseThrow(() -> new EntityNotFound("Raffle", request.getIdRifa()));

        if (raffleEntity.getOwner().getEstado() != UserStatus.ACTIVO) {
            throw new EntityNotFound("User", raffleEntity.getOwner().getSlug());
        }

        if (reservationRepository.countByRaffle_IdAndCompradorDniAndEstado(
                raffleEntity.getId(), request.getDni(), ReservationStatus.PENDIENTE) >= 3) {
            throw new MaxReservationWithDni(request.getDni());
        }

        raffleExpirationService.actualizarSiExpiro(raffleEntity);

        if (request.getComprobante() == null) {
            throw new ReceiptRequired();
        }

        if (request.getNumeros().stream().distinct().count() != request.getNumeros().size()) {
            throw new DuplicatedNumbers();
        }

        if (raffleEntity.getEstado() != RaffleStatus.ACTIVA) {
            throw new RaffleNotActive(raffleEntity.getId());
        }

        List<RaffleNumberEntity> raffleNumbersList = raffleNumberRepository
                .findByRaffleAndNumeroIn(raffleEntity, request.getNumeros());

        if (raffleNumbersList.size() != request.getNumeros().size()) {
            throw new RaffleNumbersNotFound(raffleEntity.getId());
        }

        for (RaffleNumberEntity n : raffleNumbersList) {
            if (n.getEstado() != NumberStatus.DISPONIBLE) {
                throw new RaffleNumberNotAvailable(n.getNumero());
            }
        }

        List<Integer> numbersList = request.getNumeros().stream().distinct().sorted().toList();

        if (numbersList.size() > raffleEntity.getMaximoPorCompra()) {
            throw new MaxNumbersPerPurchaseExceeded(raffleEntity.getMaximoPorCompra());
        }

        String linkImage = subirImagenUseCase.subirComprobante(request.getComprobante());

        BigDecimal monto = raffleEntity.getPrecioPorNumero()
                .multiply(BigDecimal.valueOf(raffleNumbersList.size()));

        ReservationEntity reservationEntity =  new ReservationEntity();
        reservationEntity.setRaffle(raffleEntity);
        reservationEntity.setNumerosSolicitados(numbersList);
        reservationEntity.setCompradorNombre(request.getNombre());
        reservationEntity.setCompradorApellido(request.getApellido());
        reservationEntity.setCompradorDni(request.getDni());
        reservationEntity.setCompradorWhatsapp(request.getWhatsapp());
        reservationEntity.setCompradorDireccion(request.getDireccion());
        reservationEntity.setComprobanteUrl(linkImage);
        reservationEntity.setMonto(monto);
        reservationEntity.setCreadoEn(Instant.now());

        reservationRepository.save(reservationEntity);

        for (RaffleNumberEntity raffleNumberEntity : raffleNumbersList) {
            raffleNumberEntity.setReservation(reservationEntity);
            raffleNumberEntity.setEstado(NumberStatus.RESERVADO);
        }

        return null;
    }

    @Override
    public Class<CrearReservaRequest> getRequestType() {
        return CrearReservaRequest.class;
    }
}
