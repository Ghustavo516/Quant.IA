package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.infrastructure.database.entities.UsuarioEntity;
import com.quantia.infrastructure.database.repository.UsuarioTelegramRepositoryCustom;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UsuarioTelegramRepositoryCustomImpl implements UsuarioTelegramRepositoryCustom {

    private final EntityManager entityManager;

    public UsuarioTelegramRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<UsuarioEntity> buscarParaAlteracao(Long id) {
        return entityManager
                .createQuery(
                        "select u from UsuarioEntity u where u.idUsuario = :id",
                        UsuarioEntity.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }
}
