package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.LancamentoRendaFixaGateway;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.LancamentoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.mappers.LancamentoRendaFixaEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.LancamentoRendaFixaRepository;
import com.tracker.deepvalue.infrastructure.database.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaFixaGatewayImpl implements LancamentoRendaFixaGateway {

    private final LancamentoRendaFixaRepository repository;

    private final LancamentoRendaFixaEntityMapper mapper;

    @Override
    public LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain) {
        var entity = mapper.toLancamentoRendaFixaEntity(domain);
        return mapper.toLancamentoRendaFixaDomain(repository.save(entity));
    }
}
