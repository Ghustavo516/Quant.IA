package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.LancamentoRendaVariavelGateway;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.LancamentoRendaVariavelEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.LancamentoRendaVariavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaVariavelGatewayImpl implements LancamentoRendaVariavelGateway {

    private final LancamentoRendaVariavelRepository repository;

    private final LancamentoRendaVariavelEntityMapper mapper;

    @Override
    public LancamentoVariavelDomain saveOrUpdate(LancamentoVariavelDomain domain) {
        var entity = mapper.toLancamentoVariavelEntity(domain);
        return mapper.toLancamentoVariavelDomain(repository.save(entity));
    }
}
