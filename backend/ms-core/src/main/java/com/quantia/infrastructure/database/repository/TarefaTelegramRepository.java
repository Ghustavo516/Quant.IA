package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TarefaTelegramRepository extends JpaRepository<TarefaTelegramEntity, Long> {
    boolean existsByChave(String chave);

    long countByChaveStartingWithAndEstadoNot(String prefixo, TarefaTelegramEntity.Estado estado);

    @Query("select t.id from TarefaTelegramEntity t where t.chave like :prefixo and t.estado = :pendente and t.rapida = :rapida and not exists (select a.id from TarefaTelegramEntity a where a.chave like :prefixo and a.chatId = t.chatId and a.id < t.id and a.estado <> :concluida) order by t.id")
    List<Long> proximas(@Param("prefixo") String prefixo, @Param("rapida") boolean rapida, @Param("pendente") TarefaTelegramEntity.Estado pendente, @Param("concluida") TarefaTelegramEntity.Estado concluida, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TarefaTelegramEntity t where t.id = :id")
    Optional<TarefaTelegramEntity> bloquear(@Param("id") Long id);

    List<TarefaTelegramEntity> findTop20ByChaveStartingWithAndEstadoAndEntregueFalseAndTentativasEnvioLessThanAndProximaTentativaLessThanEqualOrderByIdAsc(String prefixo, TarefaTelegramEntity.Estado estado, int limite, LocalDateTime agora);

    @Modifying
    @Query("update TarefaTelegramEntity t set t.estado = :pendente where t.chave like :prefixo and t.estado = :executando and (:rapida is null or t.rapida = :rapida)")
    int recuperarInterrompidas(@Param("rapida") Boolean rapida, @Param("prefixo") String prefixo, @Param("pendente") TarefaTelegramEntity.Estado pendente, @Param("executando") TarefaTelegramEntity.Estado executando);
}
