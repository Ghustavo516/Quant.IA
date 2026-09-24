package com.quantia.application.usecase.alerta;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

public interface AtualizaAlertaUseCase {

    AlertaDomain atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum);
}
