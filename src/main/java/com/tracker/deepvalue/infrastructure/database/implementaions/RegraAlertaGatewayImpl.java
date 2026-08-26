package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.RegraAlertaGateway;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.RegraAlertaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.RegraAlertaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegraAlertaGatewayImpl implements RegraAlertaGateway {

    private final RegraAlertaRepository repository;

    private final RegraAlertaEntityMapper mapper;

    @Override
    public Optional<RegraAlertaDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toRegraAlertaDomain);
    }

    @Override
    public RegraAlertaDomain saveOrUpdate(RegraAlertaDomain domain) {
        var entity = mapper.toRegraAlertaEntity(domain);
        return mapper.toRegraAlertaDomain(repository.save(entity));
    }

    @Override
    public void delete(RegraAlertaDomain domain) {
        var entity = mapper.toRegraAlertaEntity(domain);
        repository.delete(entity);
    }
}
