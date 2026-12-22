package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.TarefaTelegramEntity;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TarefaTelegramRepositoryCustom {

    List<Long> proximas(String prefixo, boolean rapida, TarefaTelegramEntity.Estado pendente,
                        TarefaTelegramEntity.Estado concluida, Pageable page);

    Optional<TarefaTelegramEntity> bloquear(Long id);

    int recuperarInterrompidas(Boolean rapida, String prefixo, TarefaTelegramEntity.Estado pendente,
                               TarefaTelegramEntity.Estado executando);
}
