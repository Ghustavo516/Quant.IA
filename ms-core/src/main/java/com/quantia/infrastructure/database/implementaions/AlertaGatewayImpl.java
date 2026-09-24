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
    public Optional<AlertaDomain> getAlertaById(Long id) {
        return repository.findById(id).map(mapper::toAlertaDomain);
    }

    @Override
    public List<AlertaDomain> getAllAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        List<AlertaEntity> entities = statusAlertaEnum == null
                ? repository.buscarPorCarteira(idCarteira)
                : repository.buscarPorCarteiraEStatus(idCarteira, statusAlertaEnum);

        return entities.stream()
                .map(mapper::toAlertaDomain).toList();
    }

    @Override
    public AlertaDomain saveOrUpdateAlerta(AlertaDomain domain) {
        var entity = mapper.toAlertaEntity(domain);
        return mapper.toAlertaDomain(repository.save(entity));
    }

    @Override
    public void deleteAlerta(AlertaDomain alertaDomain) {
        var entity = mapper.toAlertaEntity(alertaDomain);
        repository.delete(entity);
    }
}
