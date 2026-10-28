package com.quantia.entrypoint.controllers.mappers;

import com.tracker.deepValueDomain.gen.model.*;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AtivoDtoMappers {

    AtivoDtoMappers INSTANCE = Mappers.getMapper(AtivoDtoMappers.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carteiraDomain.id", source = "idCarteira")
    @Mapping(target = "lancamentos", ignore = true)
    @Mapping(target = "alertas", ignore = true)
    AtivoRendaFixaDomain toAtivoRendaFixaDomain(AtivoRequestDto requestDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carteiraDomain.id", source = "idCarteira")
    @Mapping(target = "cotacoes", ignore = true)
    @Mapping(target = "eventosCorporativos", ignore = true)
    @Mapping(target = "lancamentos", ignore = true)
    AtivoVariavelDomain toAtivoRendaVariavelDomain(AtivoRequestDto requestDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carteiraDomain", ignore = true)
    @Mapping(target = "lancamentos", ignore = true)
    @Mapping(target = "alertas", ignore = true)
    AtivoRendaFixaDomain toAtivoRendaFixaDomain(AtivoCarteiraRequestDto requestDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "carteiraDomain", ignore = true)
    @Mapping(target = "cotacoes", ignore = true)
    @Mapping(target = "eventosCorporativos", ignore = true)
    @Mapping(target = "lancamentos", ignore = true)
    AtivoVariavelDomain toAtivoRendaVariavelDomain(AtivoCarteiraRequestDto requestDto);

    default AtivoResponseDto toTicketResponseDto(AtivoDomain ativoDomain) {
        if (ativoDomain == null) {
            return null;
        }

        AtivoResponseDto response = new AtivoResponseDto()
                .id(ativoDomain.getId())
                .nome(ativoDomain.getNome())
                .precoAtual(ativoDomain.getPrecoAtual())
                .categoriaEnum(ativoDomain.getCategoriaEnum() == null ? null : CategoriaEnumDto.valueOf(ativoDomain.getCategoriaEnum().name()));

        if (ativoDomain.getCarteiraDomain() != null) {
            response.setIdCarteira(ativoDomain.getCarteiraDomain().getId());
        }

        if (ativoDomain instanceof AtivoRendaFixaDomain rendaFixa) {
            response.setTipoRendaFixaEnum(rendaFixa.getTipoRendaFixaEnum() == null ? null : TipoRendaFixaEnumDto.valueOf(rendaFixa.getTipoRendaFixaEnum().name()));
            response.setIndexadorEnum(rendaFixa.getIndexadorEnum() == null ? null : IndexadorEnumDto.valueOf(rendaFixa.getIndexadorEnum().name()));
            response.setTaxaContratada(rendaFixa.getTaxaContratada());
            response.setDataVencimento(rendaFixa.getDataVencimento());
        }

        if (ativoDomain instanceof AtivoVariavelDomain variavel) {
            response.setCodigo(variavel.getCodigo());
            response.setTipoVariavelEnum(variavel.getTipoVariavelEnum() == null ? null : TipoVariavelEnumDto.valueOf(variavel.getTipoVariavelEnum().name()));
            response.setSetor(variavel.getSetor());
        }

        return response;
    }

    default AtivoResumoResponseDto toAtivoResumoResponseDto(AtivoDomain ativoDomain) {
        if (ativoDomain == null) {
            return null;
        }

        AtivoResumoResponseDto response = new AtivoResumoResponseDto()
                .id(ativoDomain.getId())
                .nome(ativoDomain.getNome())
                .precoAtual(ativoDomain.getPrecoAtual())
                .categoriaEnum(ativoDomain.getCategoriaEnum() == null ? null : CategoriaEnumDto.valueOf(ativoDomain.getCategoriaEnum().name()));

        if (ativoDomain instanceof AtivoRendaFixaDomain rendaFixa) {
            response.setTipoRendaFixaEnum(rendaFixa.getTipoRendaFixaEnum() == null ? null : TipoRendaFixaEnumDto.valueOf(rendaFixa.getTipoRendaFixaEnum().name()));
            response.setIndexadorEnum(rendaFixa.getIndexadorEnum() == null ? null : IndexadorEnumDto.valueOf(rendaFixa.getIndexadorEnum().name()));
            response.setTaxaContratada(rendaFixa.getTaxaContratada());
            response.setDataVencimento(rendaFixa.getDataVencimento());
        }

        if (ativoDomain instanceof AtivoVariavelDomain variavel) {
            response.setCodigo(variavel.getCodigo());
            response.setTipoVariavelEnum(variavel.getTipoVariavelEnum() == null ? null : TipoVariavelEnumDto.valueOf(variavel.getTipoVariavelEnum().name()));
            response.setSetor(variavel.getSetor());
        }

        return response;
    }
}
