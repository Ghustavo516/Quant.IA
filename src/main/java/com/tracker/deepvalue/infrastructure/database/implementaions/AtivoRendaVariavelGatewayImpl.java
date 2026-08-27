package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AtivoRendaVariavelGateway;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.AtivoRendaVariavelEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AtivoRendaVariavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AtivoRendaVariavelGatewayImpl implements AtivoRendaVariavelGateway {

    private final AtivoRendaVariavelRepository repository;

    private final AtivoRendaVariavelEntityMapper mapper;

    @Override
    public AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain) {
        var entity = mapper.toAtivoRendaVariavelEntity(domain);
        return mapper.toAtivoRendaVariavelDomain(repository.save(entity));
    }
}
