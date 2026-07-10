package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.application.dto.TicketFilter;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TicketGateway {

    TicketDomain getById(Long id);

    Page<TicketDomain> findAll(TicketFilter filter, Pageable pageable);

    void save(TicketDomain ticketDomain);

    void delete(TicketDomain ticketDomain);

}
