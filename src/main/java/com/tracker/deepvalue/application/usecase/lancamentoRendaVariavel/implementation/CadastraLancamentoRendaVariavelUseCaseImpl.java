package com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.implementation;

import com.tracker.deepvalue.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.LancamentoRendaVariavelDomainService;
import com.tracker.deepvalue.domain.model.CarteiraDomain;
import com.tracker.deepvalue.domain.model.LancamentoVariavelDomain;

public class CadastraLancamentoRendaVariavelUseCaseImpl implements CadastraLancamentoRendaVariavelUseCase {

    private final LancamentoRendaVariavelDomainService service;

    public CadastraLancamentoRendaVariavelUseCaseImpl(LancamentoRendaVariavelDomainService lancamentoRendaVariavelDomainService) {
        this.service = lancamentoRendaVariavelDomainService;
    }

    @Override
    public LancamentoVariavelDomain cadastraLancamentoRendaVariavel(Long idCarteira, LancamentoVariavelDomain domain) {
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(idCarteira);
        domain.setCarteiraDomain(carteira);
        return service.saveOrUpdate(domain);
    }
}
