package com.tracker.deepvalue.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.tracker.deepvalue.domain.enums.FonteEnum;
import com.tracker.deepvalue.domain.enums.IndexadorEnum;
import com.tracker.deepvalue.domain.enums.TipoOperacaoEnum;
import com.tracker.deepvalue.domain.enums.TipoRendaFixaEnum;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.LancamentoDomain;
import com.tracker.deepvalue.domain.model.LancamentoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LancamentoDtoMappers {

    LancamentoDtoMappers INSTANCE = Mappers.getMapper(LancamentoDtoMappers.class);

    default LancamentoRendaFixaDomain toLancamentoRendaFixaDomain(LancamentoRequestDto request) {
        if (request == null) {
            return null;
        }

        LancamentoRendaFixaDomain domain = new LancamentoRendaFixaDomain();
        domain.setData(map(request.getData()));
        domain.setTipoOperacaoEnum(map(request.getTipoOperacaoEnum()));
        domain.setFonteEnum(map(request.getFonteEnum()));
        domain.setTipoRendaFixaEnum(map(request.getTipoRendaFixaEnum()));
        domain.setIndexadorEnum(map(request.getIndexadorEnum()));
        domain.setValorAplicado(request.getValorAplicado());

        AtivoRendaFixaDomain ativo = new AtivoRendaFixaDomain();
        ativo.setId(request.getIdAtivo());
        domain.setAtivoDomain(ativo);
        return domain;
    }

    default LancamentoVariavelDomain toLancamentoRendaVariavelDomain(LancamentoRequestDto request) {
        if (request == null) {
            return null;
        }

        LancamentoVariavelDomain domain = new LancamentoVariavelDomain();
        domain.setData(map(request.getData()));
        domain.setTipoOperacaoEnum(map(request.getTipoOperacaoEnum()));
        domain.setFonteEnum(map(request.getFonteEnum()));
        domain.setQuantidade(request.getQuantidade());
        domain.setPrecoUnitario(request.getPrecoUnitario());

        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(request.getIdAtivo());
        domain.setAtivoDomain(ativo);
        return domain;
    }

    default LancamentoResponseDto toLancamentoResponseDto(LancamentoDomain domain) {
        if (domain == null) {
            return null;
        }

        LancamentoResponseDto response = new LancamentoResponseDto()
                .id(domain.getId())
                .data(map(domain.getData()))
                .tipoOperacaoEnum(domain.getTipoOperacaoEnum() == null ? null : TipoOperacaoEnumDto.valueOf(domain.getTipoOperacaoEnum().name()))
                .fonteEnum(domain.getFonteEnum() == null ? null : FonteEnumDto.valueOf(domain.getFonteEnum().name()));

        if (domain.getCarteiraDomain() != null) {
            response.setIdCarteira(domain.getCarteiraDomain().getId());
        }
        if (domain.getAtivoDomain() != null) {
            response.setIdAtivo(domain.getAtivoDomain().getId());
            response.setCategoriaEnum(domain.getAtivoDomain().getCategoriaEnum() == null ? null : CategoriaEnumDto.valueOf(domain.getAtivoDomain().getCategoriaEnum().name()));
        }
        if (domain instanceof LancamentoRendaFixaDomain rendaFixa) {
            response.setTipoRendaFixaEnum(rendaFixa.getTipoRendaFixaEnum() == null ? null : TipoRendaFixaEnumDto.valueOf(rendaFixa.getTipoRendaFixaEnum().name()));
            response.setIndexadorEnum(rendaFixa.getIndexadorEnum() == null ? null : IndexadorEnumDto.valueOf(rendaFixa.getIndexadorEnum().name()));
            response.setValorAplicado(rendaFixa.getValorAplicado());
        }
        if (domain instanceof LancamentoVariavelDomain variavel) {
            response.setQuantidade(variavel.getQuantidade());
            response.setPrecoUnitario(variavel.getPrecoUnitario());
        }

        return response;
    }

    default LocalDateTime map(OffsetDateTime value) {
        return value == null ? null : value.toLocalDateTime();
    }

    default OffsetDateTime map(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }

    default TipoOperacaoEnum map(TipoOperacaoEnumDto value) {
        return value == null ? null : TipoOperacaoEnum.valueOf(value.name());
    }

    default FonteEnum map(FonteEnumDto value) {
        return value == null ? null : FonteEnum.valueOf(value.name());
    }

    default TipoRendaFixaEnum map(TipoRendaFixaEnumDto value) {
        return value == null ? null : TipoRendaFixaEnum.valueOf(value.name());
    }

    default IndexadorEnum map(IndexadorEnumDto value) {
        return value == null ? null : IndexadorEnum.valueOf(value.name());
    }
}
