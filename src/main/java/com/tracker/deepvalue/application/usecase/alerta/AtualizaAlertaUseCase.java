package com.tracker.deepvalue.application.usecase.alerta;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;

public interface AtualizaAlertaUseCase {

    void atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum);
}
