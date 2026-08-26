package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.AtivoVariavelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtivoRendaVariavelRepository extends JpaRepository<AtivoVariavelEntity, Long> {
}
