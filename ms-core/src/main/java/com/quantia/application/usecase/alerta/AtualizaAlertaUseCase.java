package com.quantia.application.usecase.alerta;

import com.quantia.domain.enums.StatusAlertaEnum;

public interface AtualizaAlertaUseCase {

    void atualizaAlerta(Long idAlerta, StatusAlertaEnum statusAlertaEnum);
}
