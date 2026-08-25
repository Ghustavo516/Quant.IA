package com.tracker.deepvalue.domain.domainService.implementations;

import com.tracker.deepvalue.application.gateway.RegraAlertaGateway;
import com.tracker.deepvalue.domain.domainService.RegraAlertaDomainService;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public class RegraAlertaDomainServiceImpl implements RegraAlertaDomainService {

    private final RegraAlertaGateway regraAlertaGateway;

    public RegraAlertaDomainServiceImpl(RegraAlertaGateway regraAlertaGateway) {
        this.regraAlertaGateway = regraAlertaGateway;
    }

    @Override
    public RegraAlertaDomain getId(Long id) {
        return null;
    }

    @Override
    public RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain) {
        return null;
    }

    @Override
    public void delete(RegraAlertaDomain domain) {

    }
}
