package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = AlertaDtoMappers.class)
public interface CarteiraDtoMappers {

    CarteiraDtoMappers INSTANCE = Mappers.getMapper(CarteiraDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "ativos", ignore = true)
    CarteiraDomain toCarteiraDomain(CarteiraRequestDto request);

    default CarteiraResponseDto toCarteiraResponseDto(CarteiraDomain domain) {
        if (domain == null) {
            return null;
        }

        return new CarteiraResponseDto()
                .id(domain.getId())
                .idUsuario(domain.getIdUsuario())
                .nome(domain.getNome())
                .dataCriacao(map(domain.getDataCriacao()))
                .ativos(toAtivoResumoResponseDtoList(domain.getAtivos()));
    }

    default List<com.tracker.deepValueDomain.gen.model.AtivoResumoResponseDto> toAtivoResumoResponseDtoList(List<AtivoDomain> ativos) {
        return ativos == null ? null : ativos.stream()
                .map(AtivoDtoMappers.INSTANCE::toAtivoResumoResponseDto)
                .toList();
    }

    default OffsetDateTime map(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
