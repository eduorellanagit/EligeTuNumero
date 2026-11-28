package com.eligetunumero.web.user.domain.port;

import com.eligetunumero.web.common.enums.AuthProvider;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByAuthProviderAndProviderId(AuthProvider authProvider, String providerId);
    Optional<UserEntity> findBySlug(String slug);
    boolean existsBySlug(String slug);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update UserEntity u set u.creditos = u.creditos - :costo where u.id = :id and u.creditos >= :costo")
    int descontarCreditos(@Param("id") Long id, @Param("costo") int costo);

    @Modifying(flushAutomatically = true)
    @Query("update UserEntity u set u.creditos = u.creditos + :cantidad where u.id = :id")
    void acreditarCreditos(@Param("id") Long id, @Param("cantidad") int cantidad);

}
