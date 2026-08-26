package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.LancamentoRendaFixaGateway;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.LancamentoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LancamentoRendaFixaGatewayImpl implements LancamentoRendaFixaGateway {

    private final LancamentoRepository repository;

    private final LancamentoEntityMapper mapper;

    @Override
    public LancamentoRendaFixaDomain saveOrUpdate(LancamentoRendaFixaDomain domain) {
        return null;
    }
}
