package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.application.dto.AlertaFilter;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;
import java.util.Optional;

public interface AlertaGateway {

    Optional<AlertaDomain> findById(Long id);

    Page<AlertaDomain> findAll(AlertaFilter filter, Pageable pageable);

    AlertaDomain saveOrUpdate(AlertaDomain alertaDomain);

    void delete(AlertaDomain alertaDomain);
}
