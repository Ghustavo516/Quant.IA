package com.tracker.deepvalue.application.gateway;

import com.tracker.deepvalue.application.dto.TicketFilter;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface TicketGateway {

    Optional<TicketDomain> findById(Long id);

    Page<TicketDomain> findAll(TicketFilter filter, Pageable pageable);

    TicketDomain saveOrUpdate(TicketDomain ticketDomain);

    void delete(TicketDomain ticketDomain);

}
