package com.quantia.domain.model;

import com.quantia.domain.enums.CategoriaEnum;
import com.quantia.domain.enums.IndexadorEnum;
import com.quantia.domain.enums.TipoRendaFixaEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class AtivoRendaFixaDomain extends AtivoDomain {

    private TipoRendaFixaEnum tipoRendaFixaEnum;
    private IndexadorEnum indexadorEnum;
    private BigDecimal taxaContratada;
    private LocalDate dataVencimento;
    private List<LancamentoRendaFixaDomain> lancamentos;
    private List<AlertaDomain> alertas;

    public AtivoRendaFixaDomain() {
        setCategoriaEnum(CategoriaEnum.RENDA_FIXA);
    }
}
