package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.NotificacaoAlertaEntity;
import com.quantia.infrastructure.database.enums.StatusNotificacaoEnum;

import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface NotificacaoAlertaRepositoryCustom {

    List<Long> buscarDisponiveis(LocalDateTime agora, Collection<StatusNotificacaoEnum> status,
                                  Pageable pagina);

    Optional<NotificacaoAlertaEntity> bloquear(Long id);
}
