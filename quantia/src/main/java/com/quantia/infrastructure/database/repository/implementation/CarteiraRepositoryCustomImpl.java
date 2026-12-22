package com.quantia.infrastructure.database.repository.implementation;

import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.repository.CarteiraRepositoryCustom;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CarteiraRepositoryCustomImpl implements CarteiraRepositoryCustom {

    private final EntityManager entityManager;

    public CarteiraRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Optional<CarteiraEntity> buscarParaAlteracao(Long id, Long usuarioId) {
        return entityManager
                .createQuery(
                        "select c from CarteiraEntity c where c.id = :id and c.idUsuario ="
                                + " :usuarioId",
                        CarteiraEntity.class)
                .setParameter("id", id)
                .setParameter("usuarioId", usuarioId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .findFirst();
    }

    @Override
    public List<CarteiraEntity> buscarPorUsuario(Long idUsuario) {
        return entityManager
                .createQuery(
                        "select c from CarteiraEntity c where c.idUsuario = :idUsuario",
                        CarteiraEntity.class)
                .setParameter("idUsuario", idUsuario)
                .getResultList();
    }
}
