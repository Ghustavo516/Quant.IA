package com.quantia.infrastructure.database.implementaions;

import com.quantia.application.gateway.EventoCorporativoGateway;
import com.quantia.domain.model.EventoCorporativoDomain;
import com.quantia.infrastructure.database.mappers.EventoCorporativoEntityMapper;
import com.quantia.infrastructure.database.repository.EventoCorporativoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventoCorporativoGatewayImpl implements EventoCorporativoGateway {

    private final EventoCorporativoRepository repository;

    private final EventoCorporativoEntityMapper mapper;

    @Override
    public Optional<EventoCorporativoDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toEventoCorporativoDomain);
    }

    @Override
    public List<EventoCorporativoDomain> getAll() {
        return repository.findAll().stream()
                .map(mapper::toEventoCorporativoDomain).toList();
    }

    @Override
    public EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain) {
        var entity = mapper.toEventoCorporativoEntity(domain);
        return mapper.toEventoCorporativoDomain(repository.save(entity));
    }

    @Override
    public void delete(EventoCorporativoDomain domain) {
        var entity = mapper.toEventoCorporativoEntity(domain);
        repository.delete(entity);
    }
}
