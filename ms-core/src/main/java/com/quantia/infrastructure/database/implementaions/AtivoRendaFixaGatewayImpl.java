package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.AtivoRendaFixaGateway;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.infrastructure.database.mappers.AtivoRendaFixaEntityMapper;
import com.quantia.infrastructure.database.repository.AtivoRendaFixaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AtivoRendaFixaGatewayImpl implements AtivoRendaFixaGateway {

    private final AtivoRendaFixaRepository repository;

    private final AtivoRendaFixaEntityMapper mapper;

    @Override
    public AtivoRendaFixaDomain saveOrUpdateAtivoRendaFixa(AtivoRendaFixaDomain domain) {
        var entity = mapper.toAtivoRendaFixaEntity(domain);
        return mapper.toAtivoRendaFixaDomain(repository.save(entity));
    }
}
