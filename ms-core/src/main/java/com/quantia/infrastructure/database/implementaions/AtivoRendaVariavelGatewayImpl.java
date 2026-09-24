package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AtivoRendaVariavelGateway;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.mappers.AtivoRendaVariavelEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoRendaVariavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AtivoRendaVariavelGatewayImpl implements AtivoRendaVariavelGateway {

    private final AtivoRendaVariavelRepository repository;

    private final AtivoRendaVariavelEntityMapper mapper;

    @Override
    public AtivoVariavelDomain saveOrUpdateAtivoRendaVariavel(AtivoVariavelDomain domain) {
        var entity = mapper.toAtivoRendaVariavelEntity(domain);
        return mapper.toAtivoRendaVariavelDomain(repository.save(entity));
    }
}
