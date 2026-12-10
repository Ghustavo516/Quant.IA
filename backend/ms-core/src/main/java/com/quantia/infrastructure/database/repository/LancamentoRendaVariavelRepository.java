package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LancamentoRendaVariavelRepository extends JpaRepository<LancamentoVariavelEntity, Long> {

    List<LancamentoVariavelEntity> findByPosicaoId(Long posicaoId);

    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "posicao")
    List<LancamentoVariavelEntity> findByPosicaoIdInOrderByDataAscIdAsc(List<Long> posicoes);

    List<LancamentoVariavelEntity> findByPosicaoIdOrderByDataAscIdAsc(Long posicaoId);
}
