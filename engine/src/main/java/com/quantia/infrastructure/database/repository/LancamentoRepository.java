package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.LancamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LancamentoRepository extends JpaRepository<LancamentoEntity, Long> {
}
