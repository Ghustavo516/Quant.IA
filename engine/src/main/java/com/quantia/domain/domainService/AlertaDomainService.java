package com.quantia.domain.domainService;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.util.List;


public interface AlertaDomainService {

    AlertaDomain consultaPorId(Long idAlerta);

    List<AlertaDomain> consultaAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum);

    AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain);

    void deletaAlerta(AlertaDomain domain);
}
