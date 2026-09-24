package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.AtualizaEventoCorporativoUseCase;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.EventoCorporativoDomain;

public class AtualizaEventoCorporativoUseCaseImpl implements AtualizaEventoCorporativoUseCase {

    private final EventoCorporativoDomainService service;

    public AtualizaEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService) {
        this.service = eventoCorporativoDomainService;
    }

    @Override
    public EventoCorporativoDomain atualizaEventoCorporativo(Long idEventoCorporativo, EventoCorporativoDomain domain) {

        if (idEventoCorporativo == null) {
            throw new BadRequestException("Informe o evento corporativo para atualizar");
        }

        EventoCorporativoDomain eventoAtual = service.getId(idEventoCorporativo);
        eventoAtual.setTipoEventoEnum(domain.getTipoEventoEnum());
        eventoAtual.setData(domain.getData());
        eventoAtual.setValor(domain.getValor());
        return service.saveOrUpdate(eventoAtual);
    }
}
