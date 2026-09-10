package com.quantia.application.usecase.alerta;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.util.List;

public interface ConsultaAllAlertaUseCase {

    List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum);
}
