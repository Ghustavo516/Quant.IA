package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.AlertaDomain;


public interface AlertaDomainService {

    AlertaDomain consultaPorId(Long idAlerta);

    AlertaDomain cadastraOuAtualizaAlerta(AlertaDomain domain);

    void deletaAlerta(Long idAlerta);
}
