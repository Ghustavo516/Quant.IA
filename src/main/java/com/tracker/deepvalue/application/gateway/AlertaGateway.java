package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;

import java.util.List;
import java.util.Optional;

public interface AlertaGateway {

    Optional<AlertaDomain> getId(Long id);

    List<AlertaDomain> getAll(Long idCarteira, StatusAlertaEnum statusAlertaEnum);

    AlertaDomain saveOrUpdate(AlertaDomain alertaDomain);

    void delete(AlertaDomain alertaDomain);
}
