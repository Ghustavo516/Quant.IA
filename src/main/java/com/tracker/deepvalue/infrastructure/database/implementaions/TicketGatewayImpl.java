package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.infrastructure.database.entities.AtivoEntity;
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
    public Optional<AtivoDomain> buscaTicket(Long id) {
        return ticketRepository.findById(id).flatMap(entity ->
                Optional.ofNullable(ticketMapper.toTicketDomain(entity)));
    }

    @Override
    public List<AtivoDomain> buscaTodosTickets() {
        List<AtivoEntity> entities = ticketRepository.findAll();
        return ticketMapper.listToTicketDomain(entities);
    }

    @Override
    public AtivoDomain saveOrUpdate(AtivoDomain ativoDomain) {
        AtivoEntity entity = ticketMapper.toTicketEntity(ativoDomain);
        return ticketMapper.toTicketDomain(ticketRepository.save(entity));
    }

    @Override
    public void delete(AtivoDomain ativoDomain) {
        AtivoEntity entity = ticketMapper.toTicketEntity(ativoDomain);
        ticketRepository.delete(entity);
    }
}
