package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AtivoMercadoRepository extends JpaRepository<AtivoMercadoEntity, Long> {

    Optional<AtivoMercadoEntity> findByCodigoIgnoreCase(String codigo);
}
