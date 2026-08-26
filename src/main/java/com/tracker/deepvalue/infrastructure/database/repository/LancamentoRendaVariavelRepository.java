package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.LancamentoVariavelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRendaVariavelRepository extends JpaRepository<LancamentoVariavelEntity, Long> {
}
