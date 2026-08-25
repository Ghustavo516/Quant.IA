package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

import java.util.Optional;

public interface RegraAlertaGateway {

    Optional<RegraAlertaDomain> getId(Long id);

    RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain);

    void delete(RegraAlertaDomain domain);
}
