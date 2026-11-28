package com.eligetunumero.web.requests.domain.repository;

import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestsRepository extends JpaRepository<RequestsEntity, Long> {

    List<RequestsEntity> findAllByOrderByIdDesc();
    List<RequestsEntity> findAllByUserIdOrderByIdDesc(Long userId);

}
