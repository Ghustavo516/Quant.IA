package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.LancamentoGateway;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.LancamentoDomain;

import java.util.List;

public class LancamentoDomainServiceImpl implements LancamentoDomainService {

    private final LancamentoGateway gateway;

    public LancamentoDomainServiceImpl(LancamentoGateway lancamentoGateway) {
        this.gateway = lancamentoGateway;
    }

    @Override
    public LancamentoDomain getId(Long id) {
        return gateway.getLancamentoById(id).orElseThrow(() -> new ResourceNotFoundException("Lancamento não encontrado"));
    }

    @Override
    public List<LancamentoDomain> getAllByCarteiraId(Long idCarteira) {
        return gateway.getAllLancamentosByCarteiraId(idCarteira);
    }

    @Override
    public void delete(LancamentoDomain domain) {
        gateway.deleteLancamento(domain);
    }
}
