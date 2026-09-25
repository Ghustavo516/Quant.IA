package com.quantia.domain.domainService.implementations;

import com.quantia.application.gateway.AtivoGateway;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoDomain;

import java.util.List;

public class AtivoDomainServiceImpl implements AtivoDomainService {

    private final AtivoGateway gateway;

    public AtivoDomainServiceImpl(AtivoGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public AtivoDomain getId(Long id) {
        return gateway.getAtivoById(id).orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));
    }

    @Override
    public List<AtivoDomain> getAll() {
        return gateway.getAllAtivos();
    }

    @Override
    public List<AtivoDomain> getAllByUsuarioId(Long idUsuario) {
        return gateway.getAllAtivosByUsuarioId(idUsuario);
    }

    @Override
    public void delete(AtivoDomain domain) {
        gateway.deleteAtivo(domain);
    }
}
