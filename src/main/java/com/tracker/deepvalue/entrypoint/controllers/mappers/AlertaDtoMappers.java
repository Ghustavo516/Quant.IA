package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import com.tracker.deepvalue.domain.model.AlertaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.RegraAlertaDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR, uses = AtivoDtoMappers.class)
public interface AlertaDtoMappers {

    AlertaDtoMappers INSTANCE = Mappers.getMapper(AlertaDtoMappers.class);

    default AlertaDomain toAlertaDomain(AlertaRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        AlertaDomain domain = new AlertaDomain();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(requestDto.getIdAtivo());
        domain.setAtivoDomain(ativo);
        domain.setRegraAlertaDomain(toRegraAlertaDomainList(requestDto.getRegras()));
        return domain;
    }

    default AlertaResponseDto toAlertaResponseDto(AlertaDomain domain) {
        if (domain == null) {
            return null;
        }

        AlertaResponseDto response = new AlertaResponseDto()
                .id(domain.getId())
                .statusAlertaEnum(domain.getStatusAlertaEnum() == null ? null : StatusAlertaEnumDto.valueOf(domain.getStatusAlertaEnum().name()))
                .dataCriacao(domain.getDataCriacao())
                .regras(toRegraAlertaResponseDtoList(domain.getRegraAlertaDomain()));

        if (domain.getAtivoDomain() != null) {
            response.setIdAtivo(domain.getAtivoDomain().getId());
            response.setAtivo(AtivoDtoMappers.INSTANCE.toAtivoResumoResponseDto(domain.getAtivoDomain()));
        }

        return response;
    }

    StatusAlertaEnum toStatusAlertaEnum(StatusAlertaEnumDto statusAlertaEnumDto);

    default List<RegraAlertaDomain> toRegraAlertaDomainList(List<RegraAlertaRequestDto> regras) {
        return regras == null ? null : regras.stream()
                .map(RegraAlertaDtoMappers.INSTANCE::toRegraAlertaDomain)
                .toList();
    }

    default List<RegraAlertaResponseDto> toRegraAlertaResponseDtoList(List<RegraAlertaDomain> regras) {
        return regras == null ? null : regras.stream()
                .map(RegraAlertaDtoMappers.INSTANCE::toRegraAlertaResponseDto)
                .toList();
    }
}
