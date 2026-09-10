package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AlertaGateway;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.infrastructure.database.entities.AlertaEntity;
import com.quantia.infrastructure.database.mappers.AlertaEntityMapper;
import com.quantia.infrastructure.database.repository.AlertaRepository;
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
