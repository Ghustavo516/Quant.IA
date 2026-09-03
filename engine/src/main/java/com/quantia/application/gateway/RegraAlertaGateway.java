package com.quantia.application.gateway;

import com.quantia.domain.model.RegraAlertaDomain;

import java.util.Optional;

public interface RegraAlertaGateway {

    Optional<RegraAlertaDomain> getId(Long id);

    RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain);

    void delete(RegraAlertaDomain domain);
}
