package com.quantia.infrastructure.tasks;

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

public interface TarefaTelegramRepository extends JpaRepository<TarefaTelegram, Long> {
    boolean existsByChave(String chave);

    long countByChaveStartingWithAndEstadoNot(String prefixo, TarefaTelegram.Estado estado);

    @Query("select t.id from TarefaTelegram t where t.chave like :prefixo and t.estado = :pendente and t.rapida = :rapida and not exists (select a.id from TarefaTelegram a where a.chave like :prefixo and a.chatId = t.chatId and a.id < t.id and a.estado <> :concluida) order by t.id")
    List<Long> proximas(@Param("prefixo") String prefixo, @Param("rapida") boolean rapida, @Param("pendente") TarefaTelegram.Estado pendente, @Param("concluida") TarefaTelegram.Estado concluida, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TarefaTelegram t where t.id = :id")
    Optional<TarefaTelegram> bloquear(@Param("id") Long id);

    List<TarefaTelegram> findTop20ByChaveStartingWithAndEstadoAndEntregueFalseAndTentativasEnvioLessThanAndProximaTentativaLessThanEqualOrderByIdAsc(String prefixo, TarefaTelegram.Estado estado, int limite, LocalDateTime agora);

    @Modifying
    @Query("update TarefaTelegram t set t.estado = :pendente where t.chave like :prefixo and t.estado = :executando and (:rapida is null or t.rapida = :rapida)")
    int recuperarInterrompidas(@Param("rapida") Boolean rapida, @Param("prefixo") String prefixo, @Param("pendente") TarefaTelegram.Estado pendente, @Param("executando") TarefaTelegram.Estado executando);
}
