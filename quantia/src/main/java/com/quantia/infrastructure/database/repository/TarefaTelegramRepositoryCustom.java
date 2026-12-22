package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;
import com.quantia.infrastructure.database.enums.EstadoTarefaTelegramEnum;

import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TarefaTelegramRepositoryCustom {

    List<TarefaTelegramEntity> buscarRespostasPendentes(
            String prefixo,
            EstadoTarefaTelegramEnum estado,
            int limiteTentativas,
            LocalDateTime agora);

    List<Long> proximas(
            String prefixo,
            boolean rapida,
            EstadoTarefaTelegramEnum pendente,
            EstadoTarefaTelegramEnum concluida,
            Pageable page);

    Optional<TarefaTelegramEntity> bloquear(Long id);

    int recuperarInterrompidas(
            Boolean rapida,
            String prefixo,
            EstadoTarefaTelegramEnum pendente,
            EstadoTarefaTelegramEnum executando);
}
