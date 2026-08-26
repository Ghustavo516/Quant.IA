package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AtivoRendaFixaGateway;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.AtivoRendaFixaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AtivoRendaFixaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AtivoRendaFixaGatewayImpl implements AtivoRendaFixaGateway {

    private final AtivoRendaFixaRepository repository;

    private final AtivoRendaFixaEntityMapper mapper;

    @Override
    public AtivoRendaFixaDomain saveOrUpdate(AtivoRendaFixaDomain domain) {
        var entity = mapper.toAtivoRendaFixaEntity(domain);
        return mapper.toAtivoRendaFixaDomain(repository.save(entity));
    }
}
