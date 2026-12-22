package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;
import com.quantia.infrastructure.database.repository.TarefaTelegramRepositoryCustom;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.query.EscapeCharacter;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.data.jpa.support.PageableUtils;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class TarefaTelegramRepositoryCustomImpl implements TarefaTelegramRepositoryCustom {

    private final EntityManager entityManager;

    public TarefaTelegramRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<TarefaTelegramEntity> buscarRespostasPendentes(
            String prefixo,
            EstadoTarefaTelegramEnum estado,
            int limiteTentativas,
            LocalDateTime agora) {
        return entityManager
                .createQuery(
                        """
                        select t from TarefaTelegramEntity t
                        where :prefixo is not null
                        and t.chave like concat(:prefixo, '%') escape :escape
                        and t.estado = :estado
                        and t.entregue = false
                        and t.tentativasEnvio < :limiteTentativas
                        and t.proximaTentativa <= :agora
                        order by t.id
                        """,
                        TarefaTelegramEntity.class)
                .setParameter("prefixo", EscapeCharacter.DEFAULT.escape(prefixo))
                .setParameter("escape", EscapeCharacter.DEFAULT.getEscapeCharacter())
                .setParameter("estado", estado)
                .setParameter("limiteTentativas", limiteTentativas)
                .setParameter("agora", agora)
                .setMaxResults(20)
                .getResultList();
    }

    @Override
    public List<Long> proximas(
            String prefixo,
            boolean rapida,
            EstadoTarefaTelegramEnum pendente,
            EstadoTarefaTelegramEnum concluida,
            Pageable page) {

        String jpql =
                """
                select t.id from TarefaTelegramEntity t
                where t.chave like :prefixo
                and t.estado = :pendente
                and t.rapida = :rapida
                and not exists (select a.id from TarefaTelegramEntity a
                    where a.chave like :prefixo
                    and a.chatId = t.chatId
                    and a.id < t.id
                    and a.estado <> :concluida)
                order by t.id
                """;
        Sort ordenacao = page == null ? Sort.unsorted() : page.getSort();
        var consulta =
                entityManager
                        .createQuery(QueryUtils.applySorting(jpql, ordenacao, "t"), Long.class)
                        .setParameter("prefixo", prefixo)
                        .setParameter("pendente", pendente)
                        .setParameter("rapida", rapida)
                        .setParameter("concluida", concluida);
        if (page != null && page.isPaged()) {
            consulta.setFirstResult(PageableUtils.getOffsetAsInteger(page));
            consulta.setMaxResults(page.getPageSize());
        }
        return consulta.getResultList();
    }

    @Override
    public Optional<TarefaTelegramEntity> bloquear(Long id) {
        return entityManager
                .createQuery(
                        "select t from TarefaTelegramEntity t where t.id = :id",
                        TarefaTelegramEntity.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public int recuperarInterrompidas(
            Boolean rapida,
            String prefixo,
            EstadoTarefaTelegramEnum pendente,
            EstadoTarefaTelegramEnum executando) {
        return entityManager
                .createQuery(
                        """
                        update TarefaTelegramEntity t
                        set t.estado = :pendente
                        where t.chave like :prefixo
                        and t.estado = :executando
                        and (:rapida is null or t.rapida = :rapida)
                        """)
                .setParameter("pendente", pendente)
                .setParameter("prefixo", prefixo)
                .setParameter("executando", executando)
                .setParameter("rapida", rapida)
                .executeUpdate();
    }
}
