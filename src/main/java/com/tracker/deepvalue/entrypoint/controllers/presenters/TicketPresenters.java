package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.TicketRequestDto;
import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.TicketDtoMappers;

import java.util.List;

public class TicketPresenters {

    public static AtivoDomain toTicketDomain(TicketRequestDto ticketRequestDto) {
        return TicketDtoMappers.INSTANCE.toTicketDomain(ticketRequestDto);
    }

    public static TicketResponseDto toTicketResponseDto(AtivoDomain ativoDomain) {
        return TicketDtoMappers.INSTANCE.toTicketResponseDto(ativoDomain);
    }

    public static TicketResumoResponseDto toTicketResumoResponseDto(AtivoDomain ativoDomain) {
        return TicketDtoMappers.INSTANCE.toTicketResumoResponseDto(ativoDomain);
    }

    public static List<TicketResponseDto> toListTicketResponseDto(List<AtivoDomain> domains) {
        return TicketDtoMappers.INSTANCE.toListTicketResumoResponseDto(domains);
    }
}
