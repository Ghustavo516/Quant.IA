package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AlertaGateway;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AlertaEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.AlertaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AlertaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AlertaGatewayImpl implements AlertaGateway {

    private final AlertaRepository repository;

    private final AlertaEntityMapper mapper;

    @Override
    public Optional<AlertaDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toAlertaDomain);
    }

    @Override
    public List<AlertaDomain> getAll(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        return repository.findAll().stream()
                .map(mapper::toAlertaDomain).toList();
    }

    @Override
    public AlertaDomain saveOrUpdate(AlertaDomain domain) {
        var entity = mapper.toAlertaEntity(domain);
        return mapper.toAlertaDomain(repository.save(entity));
    }

    @Override
    public void delete(AlertaDomain alertaDomain) {
        var entity = mapper.toAlertaEntity(alertaDomain);
        repository.delete(entity);
    }
}
