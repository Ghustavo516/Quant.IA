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

import java.util.Objects;

public class CadastraAlertaUseCaseImpl implements CadastraAlertaUseCase {

    private final AlertaDomainService alertaDomainService;
    private final AtivoDomainService ativoDomainService;
    private final CarteiraDomainService carteiraDomainService;

    public CadastraAlertaUseCaseImpl(AlertaDomainService alertaDomainService,
                                     AtivoDomainService ativoDomainService,
                                     CarteiraDomainService carteiraDomainService) {
        this.alertaDomainService = alertaDomainService;
        this.ativoDomainService = ativoDomainService;
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public AlertaDomain cadastraAlerta(Long idCarteira, AlertaDomain domain) {

        if(idCarteira == null){
            throw new BadRequestException("Informe uma carteira para prosseguir com o cadastro do alerta");
        }

        if (domain.getAtivoDomain() == null || domain.getAtivoDomain().getId() == null) {
            throw new BadRequestException("Informe um ativo para cadastrar o alerta");
        }

        CarteiraDomain carteira = carteiraDomainService.getId(idCarteira);
        AtivoDomain ativo = ativoDomainService.getId(domain.getAtivoDomain().getId());

        if (ativo.getCarteiraDomain() == null
                || !Objects.equals(carteira.getId(), ativo.getCarteiraDomain().getId())) {
            throw new BadRequestException("O ativo informado não pertence à carteira");
        }

        domain.setAtivoDomain(ativo);
        domain.setStatusAlertaEnum(StatusAlertaEnum.ATIVO);
        return alertaDomainService.cadastraOuAtualizaAlerta(domain);
    }
}
