package com.quantia.application.usecase.eventoCorporativo.implementation;

import com.quantia.application.usecase.eventoCorporativo.CadastroEventoCorporativoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.EventoCorporativoDomain;

public class CadastroEventoCorporativoUseCaseImpl implements CadastroEventoCorporativoUseCase {

    private final EventoCorporativoDomainService service;
    private final AtivoDomainService ativoDomainService;

    public CadastroEventoCorporativoUseCaseImpl(EventoCorporativoDomainService eventoCorporativoDomainService,
                                                AtivoDomainService ativoDomainService) {
        this.service = eventoCorporativoDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public EventoCorporativoDomain cadastraEventoCorporativo(Long idAtivo, EventoCorporativoDomain domain) {
        if (domain.getAtivoVariavelDomain() == null || domain.getAtivoVariavelDomain().getId() == null) {
            throw new BadRequestException("Ativo variavel do evento corporativo e obrigatorio");
        }

        if(idAtivo == null){
            throw new BadRequestException("Informe um ativo para prosseguir com o cadastro de um evento corporativo");
        }

        AtivoDomain ativo = ativoDomainService.getId(idAtivo);
        if (!(ativo instanceof AtivoVariavelDomain ativoVariavel)) {
            throw new BadRequestException("Evento corporativo so pode ser cadastrado para ativo de renda variavel");
        }

        domain.setAtivoVariavelDomain(ativoVariavel);
        return service.saveOrUpdate(domain);
    }
}
