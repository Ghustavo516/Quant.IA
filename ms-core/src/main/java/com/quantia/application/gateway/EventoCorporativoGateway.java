package com.quantia.application.gateway;

import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;
import java.util.Optional;

public interface EventoCorporativoGateway {

    Optional<EventoCorporativoDomain> getEventoCorporativoById(Long idEventoCorporativo);

    List<EventoCorporativoDomain> getAllEventosCorporativosByAtivoId(Long idAtivo);

    EventoCorporativoDomain saveOrUpdateEventoCorporativo(EventoCorporativoDomain domain);

    void deleteEventoCorporativo(EventoCorporativoDomain domain);
}
