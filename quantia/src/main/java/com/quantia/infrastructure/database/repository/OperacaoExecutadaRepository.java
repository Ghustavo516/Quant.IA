package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.OperacaoExecutadaEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperacaoExecutadaRepository extends JpaRepository<OperacaoExecutadaEntity, Long> {
    Optional<OperacaoExecutadaEntity> findByAtualizacaoAndChave(String atualizacao, String chave);

    List<OperacaoExecutadaEntity> findByAtualizacaoOrderByIdAsc(String atualizacao);
}
