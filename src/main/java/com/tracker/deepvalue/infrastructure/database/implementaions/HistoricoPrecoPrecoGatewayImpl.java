package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.HistoricoPrecoGateway;
import com.tracker.deepvalue.domain.model.HistoricoPrecoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.HistoricoPrecoEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.HistoricoPrecoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.HistoricoPrecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HistoricoPrecoPrecoGatewayImpl implements HistoricoPrecoGateway {

    private final HistoricoPrecoRepository historicoPrecoRepository;
    private final HistoricoPrecoEntityMapper mapper = HistoricoPrecoEntityMapper.INSTANCE;

    @Override
    public Optional<HistoricoPrecoDomain> findById(Long id) {
        return historicoPrecoRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(mapper.toHistoricoPrecoDomain(entity)));
    }

    @Override
    public void save(HistoricoPrecoDomain domain) {
        HistoricoPrecoEntity entity = mapper.toHistoricoPrecoEntity(domain);
        historicoPrecoRepository.save(entity);
    }

    @Override
    public void delete(HistoricoPrecoDomain domain) {
        HistoricoPrecoEntity entity = mapper.toHistoricoPrecoEntity(domain);
        historicoPrecoRepository.delete(entity);
    }
}
