package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.AlertaFilter;
import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.AlertaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AlertaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertaGatewayImpl implements AlertaGateway {

    private final AlertaRepository alertaRepository;

    @Override
    public Optional<AlertaDomain> findById(Long id) {
        return alertaRepository.findById(id).flatMap(entity ->
                        Optional.ofNullable(AlertaEntityMapper.INSTANCE.toAlertaDomain(entity)));
    }

    @Override
    public Page<AlertaDomain> findAll(AlertaFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public AlertaDomain saveOrUpdate(AlertaDomain alertaDomain) {
        AlertaEntity alertaEntity = AlertaEntityMapper.INSTANCE.toAlertaEntity(alertaDomain);
        return AlertaEntityMapper.INSTANCE.toAlertaDomain(alertaRepository.save(alertaEntity));
    }

    @Override
    public void delete(AlertaDomain alertaDomain) {
        AlertaEntity entity = AlertaEntityMapper.INSTANCE.toAlertaEntity(alertaDomain);
        alertaRepository.delete(entity);
    }
}
