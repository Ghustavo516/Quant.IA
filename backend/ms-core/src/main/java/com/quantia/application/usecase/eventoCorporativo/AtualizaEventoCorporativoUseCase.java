package com.quantia.application.usecase.eventoCorporativo;

import com.quantia.domain.model.EventoCorporativoDomain;

public interface AtualizaEventoCorporativoUseCase {

    EventoCorporativoDomain atualizaEventoCorporativo(Long id, EventoCorporativoDomain domain);
}
