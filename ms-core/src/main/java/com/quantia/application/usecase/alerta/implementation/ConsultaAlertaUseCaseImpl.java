package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.ConsultaAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;
import org.hibernate.service.spi.ServiceException;

import java.rmi.server.ServerCloneException;
import java.util.Optional;

public class ConsultaAlertaUseCaseImpl implements ConsultaAlertaUseCase {

    private final AlertaDomainService alertaDomainService;

    public ConsultaAlertaUseCaseImpl(AlertaDomainService alertaDomainService) {
        this.alertaDomainService = alertaDomainService;
    }

    @Override
    public AlertaDomain consultaAlertaPorId(Long idAlerta) {

        if(idAlerta == null) {
            throw new BadRequestException("Informe um alerta para prosseguir com a consulta");
        }
        return alertaDomainService.consultaPorId(idAlerta);
    }
}
