package com.tracker.deepvalue.application.usecase.alerta;

import com.tracker.deepvalue.domain.model.AlertaDomain;

public interface CadastraAlertaUseCase {

    void cadastraAlerta(Long idCarteira, AlertaDomain domain);
}
