package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;


public interface AlertaDomainService {

    AlertaDomain consultaPorId(Long idAlerta);

    List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum);

    AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain);

    void deletaAlerta(AlertaDomain alertaDomain);
}
