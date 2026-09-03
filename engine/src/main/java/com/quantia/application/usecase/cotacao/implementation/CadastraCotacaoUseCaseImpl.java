package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.usecase.cotacao.CadastraCotacaoUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;

public class CadastraCotacaoUseCaseImpl implements CadastraCotacaoUseCase {

    private final CotacaoDomainService service;
    private final AtivoDomainService ativoDomainService;

    public CadastraCotacaoUseCaseImpl(CotacaoDomainService cotacaoDomainService,
                                      AtivoDomainService ativoDomainService) {
        this.service = cotacaoDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public CotacaoDomain cadastraCotacao(CotacaoDomain domain) {
        if (domain.getAtivoVariavelDomain() == null || domain.getAtivoVariavelDomain().getId() == null) {
            throw new BadRequestException("Ativo variavel da cotacao e obrigatorio");
        }

        AtivoDomain ativo = ativoDomainService.getId(domain.getAtivoVariavelDomain().getId());
        if (!(ativo instanceof AtivoVariavelDomain ativoVariavel)) {
            throw new BadRequestException("Cotacao so pode ser cadastrada para ativo de renda variavel");
        }

        domain.setAtivoVariavelDomain(ativoVariavel);
        return service.save(domain);
    }
}
