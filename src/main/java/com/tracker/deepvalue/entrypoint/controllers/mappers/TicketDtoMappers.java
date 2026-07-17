package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.HistoricoPrecoResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketRequestDto;
import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
import com.tracker.deepvalue.domain.model.TicketDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TicketDtoMappers {

    TicketDtoMappers INSTANCE = Mappers.getMapper(TicketDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ultimoPreco", ignore = true)
    TicketDomain toTicketDomain(TicketRequestDto ticketRequestDto);

    TicketResponseDto toTicketResponseDto(TicketDomain ticketDomain);

    TicketResumoResponseDto toTicketResumoResponseDto(TicketDomain ticketDomain);

    List<TicketResponseDto> toListTicketResumoResponseDto(List<TicketDomain> ticketDomains);
}
