package com.quantia.entrypoint.controllers.mappers;

import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.generated.model.AlertaDto;
import com.quantia.generated.model.AtivoDto;
import com.quantia.generated.model.CotacaoDto;
import com.quantia.generated.model.TipoCondicaoAlertaDto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface MercadoDtoMapper extends DataDtoMapper {

    AtivoVariavelDomain toDomain(AtivoDto ativo);

    AtivoDto toResponse(AtivoVariavelDomain ativo);

    AlertaDto toResponse(AlertaDomain alerta);

    @Mapping(target = "ativo.ticket", source = "ativo")
    CotacaoDto toResponse(CotacaoDomain cotacao);

    TipoCondicaoAlertaEnum toCondicao(TipoCondicaoAlertaDto condicao);

    List<AtivoDto> toAtivos(List<AtivoVariavelDomain> ativos);

    List<AlertaDto> toAlertas(List<AlertaDomain> alertas);
}
