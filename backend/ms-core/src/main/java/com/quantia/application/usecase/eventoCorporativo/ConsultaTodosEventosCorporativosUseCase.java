package com.quantia.application.usecase.eventoCorporativo;

import com.quantia.domain.model.EventoCorporativoDomain;

import java.util.List;

public interface ConsultaTodosEventosCorporativosUseCase {

    List<EventoCorporativoDomain> consultaTodosEventosCorporativos(Long idAtivo);
}
