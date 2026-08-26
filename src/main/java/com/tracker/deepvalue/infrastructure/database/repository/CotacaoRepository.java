package com.tracker.deepvalue.infrastructure.database.repository;

import com.tracker.deepvalue.infrastructure.database.entities.CotacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CotacaoRepository extends JpaRepository<CotacaoEntity, Long> {
}
