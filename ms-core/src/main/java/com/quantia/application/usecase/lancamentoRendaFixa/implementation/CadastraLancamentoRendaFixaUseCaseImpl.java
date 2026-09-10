package com.quantia.application.usecase.lancamentoRendaFixa.implementation;

import com.quantia.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.quantia.domain.domainService.LancamentoRendaFixaDomainService;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.LancamentoRendaFixaDomain;

public class CadastraLancamentoRendaFixaUseCaseImpl implements CadastraLancamentoRendaFixaUseCase {

    private final LancamentoRendaFixaDomainService service;

    public CadastraLancamentoRendaFixaUseCaseImpl(LancamentoRendaFixaDomainService lancamentoRendaFixaDomainService) {
        this.service = lancamentoRendaFixaDomainService;
    }

    @Override
    public LancamentoRendaFixaDomain cadastraLancamentoRendaFixa(Long idCarteira, LancamentoRendaFixaDomain domain) {
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(idCarteira);
        domain.setCarteiraDomain(carteira);
        return service.saveOrUpdate(domain);
    }
}
