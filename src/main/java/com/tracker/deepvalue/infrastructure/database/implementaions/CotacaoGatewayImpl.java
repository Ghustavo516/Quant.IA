package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.CotacaoGateway;
import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.CotacaoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.CotacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CotacaoGatewayImpl implements CotacaoGateway {

    private final CotacaoRepository repository;

    private final CotacaoEntityMapper mapper;

    @Override
    public Optional<CotacaoDomain> getId(Long id) {
        return Optional.empty();
    }

    @Override
    public CotacaoDomain saveOrUpdate(CotacaoDomain domain) {
        return null;
    }

    @Override
    public void delete(CotacaoDomain domain) {

    }
}
