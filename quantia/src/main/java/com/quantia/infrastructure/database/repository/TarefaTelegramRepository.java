package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TarefaTelegramRepository
        extends JpaRepository<TarefaTelegramEntity, Long>, TarefaTelegramRepositoryCustom {
    boolean existsByChave(String chave);

    long countByChaveStartingWithAndEstadoNot(String prefixo, EstadoTarefaTelegramEnum estado);
}
