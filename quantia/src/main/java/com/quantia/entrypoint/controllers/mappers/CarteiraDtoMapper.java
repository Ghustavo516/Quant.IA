package com.quantia.entrypoint.controllers.mappers;

import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.AtivoPosicaoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.generated.model.CarteiraResponseDto;
import com.quantia.generated.model.LancamentoResponseDto;
import com.quantia.generated.model.PosicaoResponseDto;
import com.quantia.generated.model.TipoOperacaoDto;

import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CarteiraDtoMapper extends DataDtoMapper {

    @Mapping(target = "posicoes", source = "ativoPosicaoVariavelList")
    CarteiraResponseDto toResponse(CarteiraDomain carteira);

    @Mapping(target = "ativoId", source = "ativoVariavel.id")
    @Mapping(target = "ticket", source = "ativoVariavel.ticket")
    @Mapping(target = "nome", source = "ativoVariavel.nome")
    @Mapping(target = "tipo", source = "ativoVariavel.tipo")
    @Mapping(target = "lancamentos", source = "ativoLancamentoList")
    PosicaoResponseDto toResponse(AtivoPosicaoVariavelDomain posicao);

    @Mapping(target = "tipo", source = "tipoOperacao")
    LancamentoResponseDto toResponse(AtivoLancamentoVariavelDomain lancamento);

    TipoOperacaoEnum toTipoOperacao(TipoOperacaoDto tipo);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    List<CarteiraResponseDto> toCarteiras(List<CarteiraDomain> carteiras);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    List<PosicaoResponseDto> toPosicoes(List<AtivoPosicaoVariavelDomain> posicoes);

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
    List<LancamentoResponseDto> toLancamentos(List<AtivoLancamentoVariavelDomain> lancamentos);
}
