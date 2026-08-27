package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.EventoCorporativoGateway;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.EventoCorporativoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.EventoCorporativoRepository;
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
