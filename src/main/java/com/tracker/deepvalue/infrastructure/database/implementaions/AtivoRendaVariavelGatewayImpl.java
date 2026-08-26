package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AtivoRendaVariavelGateway;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.AtivoRendaVariavelEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AtivoRendaVariavelRepository;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@NoArgsConstructor
public class AtivoRendaVariavelGatewayImpl implements AtivoRendaVariavelGateway {

    private AtivoRendaVariavelRepository repository;

    private AtivoRendaVariavelEntityMapper mapper;

    @Override
    public AtivoVariavelDomain saveOrUpdate(AtivoVariavelDomain domain) {
        var entity = mapper.toAtivoRendaVariavelEntity(domain);
        return mapper.toAtivoRendaVariavelDomain(repository.save(entity));
    }
}
