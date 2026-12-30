package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LancamentoRendaVariavelRepository extends JpaRepository<LancamentoVariavelEntity, Long> {

    @Modifying
    @Query("""
            delete from LancamentoVariavelEntity l
            where l.posicao.id in (select p.id from AtivoPosicaoEntity p where p.carteira.id = :carteiraId)
            or (l.posicao is null and l.carteira.id = :carteiraId)
            """)
    void excluirPorCarteira(Long carteiraId);

    List<LancamentoVariavelEntity> findByPosicaoId(Long posicaoId, Pageable pagina);

    @EntityGraph(attributePaths = "posicao")
    List<LancamentoVariavelEntity> findByPosicaoIdInOrderByDataAscIdAsc(List<Long> posicoes);

    List<LancamentoVariavelEntity> findByPosicaoIdOrderByDataAscIdAsc(Long posicaoId);
}
