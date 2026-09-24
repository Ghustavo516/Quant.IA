package com.quantia.application.usecase.eventoCorporativo;

import com.quantia.domain.model.EventoCorporativoDomain;

public interface CadastroEventoCorporativoUseCase {

    EventoCorporativoDomain cadastraEventoCorporativo(Long id, EventoCorporativoDomain domain);
}
