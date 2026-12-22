package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.infrastructure.database.repository.CotacaoMercadoRepositoryCustom;

import jakarta.persistence.EntityManager;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.data.jpa.support.PageableUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class CotacaoMercadoRepositoryCustomImpl implements CotacaoMercadoRepositoryCustom {

    private final EntityManager entityManager;

    public CotacaoMercadoRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Long> buscarHistoricoExpirado(LocalDateTime limite, Pageable pagina) {
        String jpql =
                """
                select c.id from CotacaoMercadoEntity c where c.data < :limite
                and exists (select n.id from CotacaoMercadoEntity n where n.ativo.id = c.ativo.id
                    and (n.data > c.data or (n.data = c.data and n.id > c.id))) order by c.id
                """;
        Sort ordenacao = pagina == null ? Sort.unsorted() : pagina.getSort();
        var consulta =
                entityManager
                        .createQuery(QueryUtils.applySorting(jpql, ordenacao, "c"), Long.class)
                        .setParameter("limite", limite);
        if (pagina != null && pagina.isPaged()) {
            consulta.setFirstResult(PageableUtils.getOffsetAsInteger(pagina));
            consulta.setMaxResults(pagina.getPageSize());
        }
        return consulta.getResultList();
    }
}
