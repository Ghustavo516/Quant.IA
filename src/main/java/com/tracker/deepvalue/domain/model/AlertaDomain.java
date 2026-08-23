package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AlertaDomain {

    private Long id;
    private CarteiraDomain carteiraDomain;
    private AtivoDomain ativoDomain;
    private StatusAlertaEnum statusAlertaEnum;
    private LocalDate dataCriacao;
    private List<RegraAlertaDomain> regraAlertaDomain;
}
