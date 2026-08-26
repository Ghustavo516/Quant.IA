package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.AtivoGateway;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.AtivoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.AtivoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AtivoGatewayImpl implements AtivoGateway {

    private final AtivoRepository repository;

    private final AtivoEntityMapper mapper;

    @Override
    public Optional<AtivoDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toAtivoDomain);
    }

    @Override
    public List<AtivoDomain> getAll() {
        return repository.findAll().stream()
                .map(mapper::toAtivoDomain).toList();
    }

    @Override
    public AtivoDomain saveOrUpdate(AtivoDomain domain) {
        var entity = mapper.toAtivotEntity(domain);
        return mapper.toAtivoDomain(repository.save(entity));
    }

    @Override
    public void delete(AtivoDomain domain) {
        var entity = mapper.toAtivotEntity(domain);
        repository.delete(entity);
    }
}
