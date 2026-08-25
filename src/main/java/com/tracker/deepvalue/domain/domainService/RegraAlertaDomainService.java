package com.tracker.deepvalue.domain.domainService;

import com.tracker.deepvalue.domain.model.RegraAlertaDomain;

public interface RegraAlertaDomainService {

    RegraAlertaDomain getId(Long id);

    RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain);

    void delete(RegraAlertaDomain domain);
}
