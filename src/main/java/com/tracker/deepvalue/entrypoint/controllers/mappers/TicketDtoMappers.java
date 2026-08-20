package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.TicketRequestDto;
import com.tracker.deepValueDomain.gen.model.TicketResponseDto;
import com.tracker.deepValueDomain.gen.model.TicketResumoResponseDto;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TicketDtoMappers {

    TicketDtoMappers INSTANCE = Mappers.getMapper(TicketDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "precoAtual", ignore = true)
    AtivoDomain toTicketDomain(TicketRequestDto ticketRequestDto);

    TicketResponseDto toTicketResponseDto(AtivoDomain ativoDomain);

    TicketResumoResponseDto toTicketResumoResponseDto(AtivoDomain ativoDomain);

    List<TicketResponseDto> toListTicketResumoResponseDto(List<AtivoDomain> ativoDomains);
}
