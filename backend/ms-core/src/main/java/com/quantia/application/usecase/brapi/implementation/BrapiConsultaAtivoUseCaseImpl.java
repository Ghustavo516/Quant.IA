package com.quantia.application.usecase.brapi.implementation;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.domain.model.BrapiDomain;
import com.quantia.domain.model.AtivoEncontradoDomain;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrapiConsultaAtivoUseCaseImpl implements BrapiConsultaAtivoUseCase {

    private final BrapiPort port;

    public BrapiConsultaAtivoUseCaseImpl(BrapiPort port) {
        this.port = port;
    }

    @Override
    public BrapiDomain consulta(String ticket) {
        return port.consultaByAtivo(ticket);
    }

    @Override
    public List<AtivoEncontradoDomain> buscarAtivos(String termo) {
        return port.buscarAtivos(termo);
    }
}
