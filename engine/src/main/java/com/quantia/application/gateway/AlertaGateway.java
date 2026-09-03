package com.quantia.application.gateway;

import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;

import java.util.List;
import java.util.Optional;

public interface AlertaGateway {

    Optional<AlertaDomain> getId(Long id);

    List<AlertaDomain> getAll(Long idCarteira, StatusAlertaEnum statusAlertaEnum);

    AlertaDomain saveOrUpdate(AlertaDomain alertaDomain);

    void delete(AlertaDomain alertaDomain);
}
