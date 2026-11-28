package com.eligetunumero.web.raffle.domain.port;

import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleNumberEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.UUID;

public interface RaffleNumberRepository extends JpaRepository<RaffleNumberEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<RaffleNumberEntity> findByRaffleAndNumeroIn(RaffleEntity raffleEntity, List<Integer> numeros);

}
