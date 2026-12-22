package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TarefaTelegramRepository extends JpaRepository<TarefaTelegramEntity, Long>, TarefaTelegramRepositoryCustom {
    boolean existsByChave(String chave);

    long countByChaveStartingWithAndEstadoNot(String prefixo, TarefaTelegramEntity.Estado estado);

    List<TarefaTelegramEntity> findTop20ByChaveStartingWithAndEstadoAndEntregueFalseAndTentativasEnvioLessThanAndProximaTentativaLessThanEqualOrderByIdAsc(String prefixo, TarefaTelegramEntity.Estado estado, int limite, LocalDateTime agora);
}
