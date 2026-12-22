package com.quantia.infrastructure.database.repository;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.infrastructure.database.entities.AlertaUsuarioEntity;

import java.util.List;
import java.util.Optional;

public interface AlertaUsuarioRepositoryCustom {

    List<Long> buscarIdsPorStatus(StatusAlertaEnum status);

    List<Object[]> buscarIdsETicketsPorStatus(StatusAlertaEnum status);

    Optional<AlertaUsuarioEntity> buscarParaAlteracao(Long id);
}
