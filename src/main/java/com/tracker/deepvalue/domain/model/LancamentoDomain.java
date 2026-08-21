package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.FonteEnum;
import com.tracker.deepvalue.domain.enums.TipoOperacaoEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@EqualsAndHashCode
@Getter
@Setter
public abstract class LancamentoDomain {

    private Long id;
    private CarteiraDomain carteiraDomain;
    private AtivoDomain ativoDomain;
    private LocalDateTime data;
    private TipoOperacaoEnum tipoOperacaoEnum;
    private FonteEnum fonteEnum;

    public AtivoVariavelDomain getAtivoVariavelDomain() {
        if (ativoDomain instanceof AtivoVariavelDomain ativoVariavelDomain) {
            return ativoVariavelDomain;
        }
        return null;
    }

    public AtivoRendaFixaDomain getAtivoRendaFixaDomain() {
        if (ativoDomain instanceof AtivoRendaFixaDomain ativoRendaFixaDomain) {
            return ativoRendaFixaDomain;
        }
        return null;
    }
}
