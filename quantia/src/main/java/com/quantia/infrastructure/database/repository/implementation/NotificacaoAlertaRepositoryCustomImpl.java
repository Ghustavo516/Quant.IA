package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;
import com.quantia.infrastructure.database.repository.NotificacaoAlertaRepositoryCustom;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.data.jpa.support.PageableUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificacaoAlertaRepositoryCustomImpl implements NotificacaoAlertaRepositoryCustom {

    private final EntityManager entityManager;

    public NotificacaoAlertaRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Long> buscarDisponiveis(
            LocalDateTime agora, Collection<StatusNotificacaoEnum> status, Pageable pagina) {
        String jpql =
                """
                select n.id from NotificacaoAlertaEntity n
                where n.status in :status
                and n.disponivelEm <= :agora order by n.id
                """;
        Sort ordenacao = pagina == null ? Sort.unsorted() : pagina.getSort();
        var consulta =
                entityManager
                        .createQuery(QueryUtils.applySorting(jpql, ordenacao, "n"), Long.class)
                        .setParameter("status", status)
                        .setParameter("agora", agora);
        if (pagina != null && pagina.isPaged()) {
            consulta.setFirstResult(PageableUtils.getOffsetAsInteger(pagina));
            consulta.setMaxResults(pagina.getPageSize());
        }
        return consulta.getResultList();
    }

    @Override
    public Optional<NotificacaoAlertaEntity> bloquear(Long id) {
        return entityManager
                .createQuery(
                        "select n from NotificacaoAlertaEntity n where n.id = :id",
                        NotificacaoAlertaEntity.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }
}
