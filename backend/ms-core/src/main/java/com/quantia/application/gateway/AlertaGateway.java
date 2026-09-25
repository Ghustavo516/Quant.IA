package com.quantia.application.gateway;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.util.List;
import java.util.Optional;

public interface AlertaGateway {

    Optional<AlertaDomain> getAlertaById(Long idAlerta);

    List<AlertaDomain> getAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum);

    AlertaDomain saveOrUpdateAlerta(AlertaDomain alertaDomain);

    void deleteAlerta(AlertaDomain alertaDomain);
}
