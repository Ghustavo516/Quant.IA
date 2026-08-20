package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.FonteEnum;
import com.tracker.deepvalue.domain.enums.TipoOperacaoEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class LancamentoDomain {

    private Long id;
    private CarteiraDomain carteiraDomain;
    private AtivoDomain ativoDomain;
    private LocalDate data;
    private TipoOperacaoEnum tipoOperacaoEnum;
    private FonteEnum fonteEnum;
}
