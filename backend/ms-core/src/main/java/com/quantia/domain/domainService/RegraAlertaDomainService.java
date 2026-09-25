package com.quantia.domain.domainService;

import com.quantia.domain.model.RegraAlertaDomain;

public interface RegraAlertaDomainService {

    RegraAlertaDomain getId(Long id);

    RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain);

    void delete(RegraAlertaDomain domain);
}
