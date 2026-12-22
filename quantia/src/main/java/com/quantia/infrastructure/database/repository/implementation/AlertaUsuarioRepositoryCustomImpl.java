package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;
import com.quantia.infrastructure.database.repository.AlertaUsuarioRepositoryCustom;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AlertaUsuarioRepositoryCustomImpl implements AlertaUsuarioRepositoryCustom {

    private final EntityManager entityManager;

    public AlertaUsuarioRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Long> buscarIdsPorStatus(StatusAlertaEnum status) {
        return entityManager.createQuery(
                        "select a.id from AlertaUsuarioEntity a where a.status = :status",
                        Long.class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public List<Object[]> buscarIdsETicketsPorStatus(StatusAlertaEnum status) {
        return entityManager.createQuery(
                        "select a.id, a.ativo.codigo from AlertaUsuarioEntity a where a.status ="
                                + " :status",
                        Object[].class)
                .setParameter("status", status)
                .getResultList();
    }

    @Override
    public Optional<AlertaUsuarioEntity> buscarParaAlteracao(Long id) {
        return entityManager.createQuery(
                        "select a from AlertaUsuarioEntity a where a.id = :id",
                AlertaUsuarioEntity.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }
}
