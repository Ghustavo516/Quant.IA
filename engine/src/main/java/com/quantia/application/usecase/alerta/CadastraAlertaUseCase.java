package com.quantia.application.usecase.alerta;

import com.quantia.domain.model.AlertaDomain;

public interface CadastraAlertaUseCase {

    void cadastraAlerta(Long idCarteira, AlertaDomain domain);
}
