package com.quantia.application.usecase.alerta.implementation;

import com.quantia.application.usecase.alerta.CadastraAlertaUseCase;
import com.quantia.domain.domainService.AlertaDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.enums.StatusAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AlertaDomain;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.CarteiraDomain;

public class CadastraAlertaUseCaseImpl implements CadastraAlertaUseCase {

    private final AlertaDomainService alertaDomainService;
    private final AtivoDomainService ativoDomainService;

    public CadastraAlertaUseCaseImpl(AlertaDomainService alertaDomainService,
                                     AtivoDomainService ativoDomainService) {
        this.alertaDomainService = alertaDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public AlertaDomain cadastraAlerta(Long idCarteira, AlertaDomain domain) {

        if(idCarteira == null){
            throw new BadRequestException("Informe uma carteira para prosseguir com o cadastro do alerta");
        }

        AtivoDomain ticket = ativoDomainService.getId(domain.getAtivoDomain().getId());
        domain.setAtivoDomain(ticket);
        domain.setStatusAlertaEnum(StatusAlertaEnum.ATIVO);
        return alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
