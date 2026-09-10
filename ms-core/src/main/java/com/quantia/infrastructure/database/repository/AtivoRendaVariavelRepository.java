package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoVariavelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtivoRendaVariavelRepository extends JpaRepository<AtivoVariavelEntity, Long> {
}
