package com.quantia.application.usecase.cotacao.implementation;

import com.quantia.application.usecase.cotacao.ConsultaTodosCotacoesUseCase;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.model.CotacaoDomain;

import java.util.List;

public class ConsultaTodosCotacoesUseCaseImpl implements ConsultaTodosCotacoesUseCase {

    private final CotacaoDomainService cotacaoDomainService;

    public ConsultaTodosCotacoesUseCaseImpl(CotacaoDomainService cotacaoDomainService) {
        this.cotacaoDomainService = cotacaoDomainService;
    }

    @Override
    public List<CotacaoDomain> consultaTodasCotacoes() {
        return cotacaoDomainService.getAll();
    }
}
