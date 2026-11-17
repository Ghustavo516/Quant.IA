package com.quantia.application.usecase.brapi.implementation;

import com.quantia.application.port.output.BrapiPort;
import com.quantia.application.usecase.brapi.BrapiConsultaAtivoUseCase;
import com.quantia.domain.model.BrapiDomain;
import org.springframework.stereotype.Service;

@Service
public class BrapiConsultaAtivoUseCaseImpl implements BrapiConsultaAtivoUseCase {

    private final BrapiPort port;

    public BrapiConsultaAtivoUseCaseImpl(BrapiPort port) {
        this.port = port;
    }

    @Override
    public BrapiDomain executar(String ticket) {
        return port.consultaByAtivo(ticket);
    }
}
