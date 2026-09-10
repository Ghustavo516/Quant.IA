package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CotacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CotacaoRepository extends JpaRepository<CotacaoEntity, Long> {
}
