package com.quantia.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.CarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CarteiraResponseDto;
import com.tracker.deepValueDomain.gen.model.AtivoCarteiraRequestDto;
import com.tracker.deepValueDomain.gen.model.CategoriaEnumDto;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.CarteiraDomain;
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
    @Mapping(target = "idUsuario", ignore = true)
    @Mapping(target = "idTelegramUser", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "ativos", expression = "java(toAtivoDomainList(request.getAtivos()))")
    CarteiraDomain toCarteiraDomain(CarteiraRequestDto request);

    default List<AtivoDomain> toAtivoDomainList(List<AtivoCarteiraRequestDto> ativos) {
        return ativos == null ? List.of() : ativos.stream()
                .map(this::toAtivoDomain)
                .toList();
    }

    default AtivoDomain toAtivoDomain(AtivoCarteiraRequestDto ativo) {
        if (ativo == null || ativo.getCategoriaEnum() == null) {
            throw new IllegalArgumentException("A categoria do ativo e obrigatoria");
        }

        if (CategoriaEnumDto.RENDA_FIXA.equals(ativo.getCategoriaEnum())) {
            return AtivoDtoMappers.INSTANCE.toAtivoRendaFixaDomain(ativo);
        }
        return AtivoDtoMappers.INSTANCE.toAtivoRendaVariavelDomain(ativo);
    }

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
