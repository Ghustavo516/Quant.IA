package com.tracker.deepvalue.application.usecase.alerta;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;

public interface ConsultaAllAlertaUseCase {

    List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum);
}
