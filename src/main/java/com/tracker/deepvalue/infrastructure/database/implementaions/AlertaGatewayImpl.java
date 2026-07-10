package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.AlertaFilter;
import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;
import java.util.Optional;

public class AlertaGatewayImpl implements AlertaGateway {

    @Override
    public Optional<AlertaDomain> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public Page<AlertaDomain> findAll(AlertaFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public void save(AlertaDomain alertaDomain) {

    }

    @Override
    public void delete(AlertaDomain alertaDomain) {

    }
}
