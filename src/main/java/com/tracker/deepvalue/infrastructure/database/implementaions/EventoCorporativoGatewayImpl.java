package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.EventoCorporativoGateway;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;
import com.tracker.deepvalue.infrastructure.database.mappers.EventoCorporativoEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.EventoCorporativoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EventoCorporativoGatewayImpl implements EventoCorporativoGateway {

    private EventoCorporativoRepository repository;

    private EventoCorporativoEntityMapper mapper;

    @Override
    public Optional<EventoCorporativoDomain> getId(Long id) {
        return repository.findById(id).map(mapper::toEventoCorporativoDomain);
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
