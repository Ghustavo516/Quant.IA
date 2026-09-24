package com.quantia.application.gateway;

import com.quantia.domain.model.RegraAlertaDomain;

import java.util.Optional;

public interface RegraAlertaGateway {

    Optional<RegraAlertaDomain> getRegraAlertaById(Long idRegraAlerta);

    RegraAlertaDomain saveOrUpdateRegraAlerta(RegraAlertaDomain domain);

    void deleteRegraAlerta(RegraAlertaDomain domain);
}
