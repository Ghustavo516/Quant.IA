package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.TicketFilter;
import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.model.TicketDomain;
import com.tracker.deepvalue.infrastructure.database.entities.TicketEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.TicketEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketGatewayImpl implements TicketGateway {

    private final TicketRepository ticketRepository;
    private final TicketEntityMapper mapper = TicketEntityMapper.INSTANCE;

    @Override
    public Optional<TicketDomain> findById(Long id) {
        return ticketRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(mapper.toTicketDomain(entity)));
    }

    @Override
    public Page<TicketDomain> findAll(TicketFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public TicketDomain saveOrUpdate(TicketDomain ticketDomain) {
        TicketEntity entity = mapper.toTicketEntity(ticketDomain);
        return mapper.toTicketDomain(ticketRepository.save(entity));
    }

    @Override
    public void delete(TicketDomain ticketDomain) {
        TicketEntity entity = mapper.toTicketEntity(ticketDomain);
        ticketRepository.delete(entity);
    }
}
