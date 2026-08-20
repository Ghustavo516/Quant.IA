package com.tracker.deepvalue.domain.model;

import com.tracker.deepvalue.domain.enums.StatusAlertaEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertaDomain {

    private Long id;
    private AtivoDomain ativoDomain;
    private RegraAlertaDomain regraAlertaDomain;
    private StatusAlertaEnum statusAlertaEnum;
}
