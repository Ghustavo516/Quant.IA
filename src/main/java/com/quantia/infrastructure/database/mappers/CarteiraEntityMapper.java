package com.quantia.infrastructure.database.mappers;

import com.quantia.domain.model.AtivoLancamentoVariavelDomain;
import com.quantia.domain.model.AtivoPosicaoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;
import com.quantia.infrastructure.database.entities.CarteiraEntity;
import com.quantia.infrastructure.database.entities.LancamentoVariavelEntity;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;

@Mapper(componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        uses = {AtivoEntityMapper.class,
            DataEntityMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CarteiraEntityMapper {

    @Mapping(target = "ativoPosicaoVariavelList", ignore = true)
    CarteiraDomain toDomain(CarteiraEntity entity);

    @Mapping(target = "ativoVariavel", source = "ativoMercado")
    @Mapping(target = "ativoLancamentoList", ignore = true)
    AtivoPosicaoVariavelDomain toDomain(AtivoPosicaoEntity entity);

    @Mapping(target = "ativoPosicao", ignore = true)
    @Mapping(target = "tipoOperacao", source = "tipoOperacaoEnum")
    AtivoLancamentoVariavelDomain toDomain(LancamentoVariavelEntity entity);

    default Integer toQuantidade(BigDecimal quantidade) {
        return quantidade == null ? null : quantidade.intValueExact();
    }
}
