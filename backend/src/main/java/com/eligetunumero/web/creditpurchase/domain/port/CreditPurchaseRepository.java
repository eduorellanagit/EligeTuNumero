package com.eligetunumero.web.creditpurchase.domain.port;

import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.annotation.Version;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditPurchaseRepository extends JpaRepository<CreditPurchaseEntity, UUID> {

    List<CreditPurchaseEntity> findAllByUsuarioOrderByCreadoEnDesc(UserEntity usuario);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CreditPurchaseEntity> findByReferenciaPago (String referenciaPago);

    // ---

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<CreditPurchaseEntity> findAllByUsuario_IdOrderByCreadoEnDesc(Long id);

}
