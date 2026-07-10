package com.tracker.deepvalue.infrastructure.database.implementaions;

import com.tracker.deepvalue.application.dto.TicketFilter;
import com.tracker.deepvalue.application.gateway.TicketGateway;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class TicketGatewayImpl implements TicketGateway {

    @Override
    public TicketDomain getById(Long id) {
        return null;
    }

    @Override
    public Page<TicketDomain> findAll(TicketFilter filter, Pageable pageable) {
        return null;
    }

    @Override
    public void save(TicketDomain ticketDomain) {

    }

    @Override
    public void delete(TicketDomain ticketDomain) {

    }
}
