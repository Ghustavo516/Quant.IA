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

    private final AlertaRepository alertaRepository;

    @Override
    public Optional<AlertaDomain> buscaAlerta(Long id) {
        return alertaRepository.findById(id)
                .map(AlertaEntityMapper.INSTANCE::toAlertaDomain);
    }

    @Override
    public List<AlertaDomain> buscaTodosAlertas(Long idCarteira, StatusAlertaEnum statusAlertaEnum) {
        List<AlertaEntity> alertas = statusAlertaEnum != null
                ? alertaRepository.findByCarteiraIdAndStatusAlertaEnum(idCarteira, statusAlertaEnum)
                : alertaRepository.findByCarteiraId(idCarteira);

        return AlertaEntityMapper.INSTANCE.toAlertaDomainList(alertas);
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
