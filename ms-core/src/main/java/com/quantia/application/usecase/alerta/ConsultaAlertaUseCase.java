package com.quantia.application.usecase.alerta;

import com.quantia.domain.model.AlertaDomain;

import java.util.Optional;

public interface ConsultaAlertaUseCase {

    AlertaDomain consultaAlertaPorId(Long idAlerta);
}
