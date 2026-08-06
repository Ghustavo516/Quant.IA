package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.model.TicketDomain;
import com.tracker.deepvalue.infrastructure.database.entities.TicketEntity;
import com.tracker.deepvalue.infrastructure.database.mappers.TicketEntityMapper;
import com.tracker.deepvalue.infrastructure.database.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketGatewayImpl implements TicketGateway {

    private final TicketRepository ticketRepository;

    private final TicketEntityMapper ticketMapper;

    @Override
    public Optional<TicketDomain> buscaTicket(Long id) {
        return ticketRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(ticketMapper.toTicketDomain(entity)));
    }

    @Override
    public List<TicketDomain> buscaTodosTickets() {
        List<TicketEntity> entities = ticketRepository.findAll();
        return ticketMapper.listToTicketDomain(entities);
    }

    @Override
    public TicketDomain saveOrUpdate(TicketDomain ticketDomain) {
        TicketEntity entity = ticketMapper.toTicketEntity(ticketDomain);
        return ticketMapper.toTicketDomain(ticketRepository.save(entity));
    }

    @Override
    public void delete(TicketDomain ticketDomain) {
        TicketEntity entity = ticketMapper.toTicketEntity(ticketDomain);
        ticketRepository.delete(entity);
    }
}
