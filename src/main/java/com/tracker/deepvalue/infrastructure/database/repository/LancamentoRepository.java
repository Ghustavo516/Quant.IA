package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.LancamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRepository extends JpaRepository<LancamentoEntity, Long> {
}
