package com.eligetunumero.web.raffle.domain.port;

import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RaffleRepository extends JpaRepository<RaffleEntity, Long> {

    Optional<RaffleEntity> findByOwner_SlugAndId(String ownerSlug, Long rifaId);
    List<RaffleEntity> findByOwnerOrderByCreadoEnDesc(UserEntity owner);

}
