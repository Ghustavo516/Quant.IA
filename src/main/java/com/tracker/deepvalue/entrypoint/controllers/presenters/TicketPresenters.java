package com.tracker.deepvalue.entrypoint.controllers.presenters;

import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketRequestDto;
import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
import com.tracker.deepvalue.domain.model.TicketDomain;
import com.tracker.deepvalue.entrypoint.controllers.mappers.TicketDtoMappers;

import java.util.List;

public class TicketPresenters {

    public static TicketDomain toTicketDomain(TicketRequestDto ticketRequestDto){
        return TicketDtoMappers.INSTANCE.toTicketDomain(ticketRequestDto);
    }
    
    public static TicketResponseDto toTicketResponseDto(TicketDomain ticketDomain){
        return TicketDtoMappers.INSTANCE.toTicketResponseDto(ticketDomain);
    }
    
    public static TicketResumoResponseDto toTicketResumoResponseDto(TicketDomain ticketDomain){
        return TicketDtoMappers.INSTANCE.toTicketResumoResponseDto(ticketDomain);
    }

    public static List<HistoricoPrecoResponseDto> toListTicketResponseDto(List<TicketDomain> domains){
        return TicketDtoMappers.INSTANCE.toListTicketResumoResponseDto(domains);
    }
}
