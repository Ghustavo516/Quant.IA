package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.CotacaoGateway;
import com.tracker.deepvalue.domain.model.CotacaoDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.CotacaoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.CotacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CotacaoGatewayImpl implements CotacaoGateway {

    private final CotacaoRepository repository;

    private final CotacaoEntityMapper mapper;

    @Override
    public Optional<CotacaoDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toCotacaoDomain);
    }

    @Override
    public List<CotacaoDomain> getAll() {
        return repository.findAll().stream()
                .map(mapper::toCotacaoDomain).toList();
    }

    @Override
    public CotacaoDomain saveOrUpdate(CotacaoDomain domain) {
        var entity = mapper.toCotacaoEntity(domain);
        return mapper.toCotacaoDomain(repository.save(entity));
    }

    @Override
    public void delete(CotacaoDomain domain) {
        var entity = mapper.toCotacaoEntity(domain);
        repository.delete(entity);
    }
}
