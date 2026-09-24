package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.RegraAlertaGateway;
import com.quantia.domain.model.RegraAlertaDomain;
import com.quantia.infrastructure.database.mappers.RegraAlertaEntityMapper;
import com.quantia.infrastructure.database.repository.RegraAlertaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegraAlertaGatewayImpl implements RegraAlertaGateway {

    private final RegraAlertaRepository repository;

    private final RegraAlertaEntityMapper mapper;

    @Override
    public Optional<RegraAlertaDomain> getRegraAlertaById(Long id) {
        return repository.findById(id).map(mapper::toRegraAlertaDomain);
    }

    @Override
    public RegraAlertaDomain saveOrUpdateRegraAlerta(RegraAlertaDomain domain) {
        var entity = mapper.toRegraAlertaEntity(domain);
        return mapper.toRegraAlertaDomain(repository.save(entity));
    }

    @Override
    public void deleteRegraAlerta(RegraAlertaDomain domain) {
        var entity = mapper.toRegraAlertaEntity(domain);
        repository.delete(entity);
    }
}
