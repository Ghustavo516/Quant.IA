package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TarefaTelegramRepository extends JpaRepository<TarefaTelegramEntity, Long> {

    boolean existsByChave(String chave);

    long countByChaveStartingWithAndEstadoNot(String prefixo, EstadoTarefaTelegramEnum estado);

    @Query("""
            select t.id from TarefaTelegramEntity t
            where t.chave like concat(:#{escape(#prefixo)}, '%') escape :#{escapeCharacter()}
            and t.estado = :estado and t.entregue = false
            and t.tentativasEnvio < :limiteTentativas and t.proximaTentativa <= :agora
            order by t.id
            """)
    List<Long> buscarRespostasPendentes(String prefixo, EstadoTarefaTelegramEnum estado, int limiteTentativas,
                                        LocalDateTime agora, Pageable pagina);

    @Query("""
            select t.id from TarefaTelegramEntity t
            where t.chave like :prefixo and t.estado = :pendente and t.rapida = :rapida
            and not exists (select a.id from TarefaTelegramEntity a
                where a.chave like :prefixo and a.chatId = t.chatId and a.id < t.id and a.estado <> :concluida)
            order by t.id
            """)
    List<Long> proximas(String prefixo, boolean rapida, EstadoTarefaTelegramEnum pendente,
                        EstadoTarefaTelegramEnum concluida, Pageable pagina);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TarefaTelegramEntity t where t.id = :id")
    Optional<TarefaTelegramEntity> bloquear(Long id);

    @Modifying
    @Query("""
            update TarefaTelegramEntity t
            set t.estado = :pendente
            where t.chave like :prefixo and t.estado = :executando
            and (:rapida is null or t.rapida = :rapida)
            """)
    int recuperarInterrompidas(Boolean rapida, String prefixo, EstadoTarefaTelegramEnum pendente,
                               EstadoTarefaTelegramEnum executando);
}
