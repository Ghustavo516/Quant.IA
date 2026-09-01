package com.tracker.deepvalue.application.usecase.eventoCorporativo.implementation;

import com.tracker.deepvalue.application.usecase.eventoCorporativo.CadastroEventoCorporativoUseCase;
import com.tracker.deepvalue.domain.domainService.AtivoDomainService;
import com.tracker.deepvalue.domain.domainService.EventoCorporativoDomainService;
import com.tracker.deepvalue.domain.exception.BadRequestException;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;
import com.tracker.deepvalue.domain.model.EventoCorporativoDomain;

public class CadastroEventoCorporativoUseCaseImpl implements CadastroEventoCorporativoUseCase {

    private final EventoCorporativoDomainService service;
    private final AtivoDomainService ativoDomainService;

    public CadastroEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService,
                                                AtivoDomainService ativoDomainService) {
        this.service = eventoCorporativoDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public EventoCorporativoDomain cadastraEventoCorporativo(EventoCorporativoDomain domain) {
        if (domain.getAtivoVariavelDomain() == null || domain.getAtivoVariavelDomain().getId() == null) {
            throw new BadRequestException("Ativo variavel do evento corporativo e obrigatorio");
        }

        AtivoDomain ativo = ativoDomainService.getId(domain.getAtivoVariavelDomain().getId());
        if (!(ativo instanceof AtivoVariavelDomain ativoVariavel)) {
            throw new BadRequestException("Evento corporativo so pode ser cadastrado para ativo de renda variavel");
        }

        domain.setAtivoVariavelDomain(ativoVariavel);
        return service.saveOrUpdate(domain);
    }
}
