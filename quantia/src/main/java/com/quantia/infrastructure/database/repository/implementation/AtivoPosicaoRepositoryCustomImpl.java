package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.domain.model.PosicaoSaldoDomain;
import com.quantia.infrastructure.database.repository.AtivoPosicaoRepositoryCustom;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AtivoPosicaoRepositoryCustomImpl implements AtivoPosicaoRepositoryCustom {

    private final EntityManager entityManager;

    public AtivoPosicaoRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<PosicaoSaldoDomain> consultarSaldos(Long usuarioId, Long carteiraId) {
        return entityManager
                .createQuery(
                        """
                        select new com.quantia.domain.model.PosicaoSaldoDomain(a.codigo, a.nome, a.tipoVariavelEnum,
                            coalesce(sum(case when l.tipoOperacaoEnum = com.quantia.domain.enums.TipoOperacaoEnum.ENTRADA
                                then l.quantidade else -l.quantidade end), 0))
                        from AtivoPosicaoEntity p join p.ativoMercado a left join p.lancamentos l
                        where p.carteira.id = :carteiraId and p.carteira.idUsuario = :usuarioId
                        group by p.id, a.codigo, a.nome, a.tipoVariavelEnum order by a.codigo
                        """,
                        PosicaoSaldoDomain.class)
                .setParameter("carteiraId", carteiraId)
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }
}
