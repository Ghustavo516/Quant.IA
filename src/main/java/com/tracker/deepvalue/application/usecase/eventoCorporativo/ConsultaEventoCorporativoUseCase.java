package com.tracker.deepvalue.application.usecase.eventoCorporativo;

import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public interface ConsultaEventoCorporativoUseCase {

    EventoCorporativoDomain consultaEventoCorporativo(Long id);
}
