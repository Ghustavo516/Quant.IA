package com.quantia.application.usecase.eventoCorporativo;

import com.quantia.domain.model.EventoCorporativoDomain;

public interface ConsultaEventoCorporativoUseCase {

    EventoCorporativoDomain consultaEventoCorporativo(Long id);
}
