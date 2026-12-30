package com.quantia.infrastructure.database.repository;

import com.quantia.domain.model.PosicaoSaldoDomain;
import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AtivoPosicaoRepository extends JpaRepository<AtivoPosicaoEntity, Long> {

    Optional<AtivoPosicaoEntity> findByCarteiraIdAndAtivoMercadoId(Long carteiraId, Long ativoId);

    @EntityGraph(attributePaths = "ativoMercado")
    List<AtivoPosicaoEntity> findByCarteiraIdIn(List<Long> carteiraIds);

    @EntityGraph(attributePaths = "ativoMercado")
    List<AtivoPosicaoEntity> findByCarteiraId(Long carteiraId);

    @Modifying
    @Query("delete from AtivoPosicaoEntity p where p.carteira.id = :carteiraId")
    void excluirPorCarteira(Long carteiraId);

    @Query("""
            select new com.quantia.domain.model.PosicaoSaldoDomain(a.codigo, a.nome, a.tipoVariavelEnum,
                coalesce(sum(case when l.tipoOperacaoEnum = com.quantia.domain.enums.TipoOperacaoEnum.ENTRADA
                    then l.quantidade else -l.quantidade end), 0))
            from AtivoPosicaoEntity p join p.ativoMercado a left join p.lancamentos l
            where p.carteira.id = :carteiraId and p.carteira.idUsuario = :usuarioId
            group by p.id, a.codigo, a.nome, a.tipoVariavelEnum
            order by a.codigo
            """)
    List<PosicaoSaldoDomain> consultarSaldos(Long usuarioId, Long carteiraId);
}
