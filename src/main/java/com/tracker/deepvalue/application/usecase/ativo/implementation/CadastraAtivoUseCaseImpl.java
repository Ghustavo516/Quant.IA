package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.tracker.deepvalue.application.usecase.ativo.CadastraAtivoUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.tracker.deepvalue.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.tracker.deepvalue.domain.domainService.CarteiraDomainService;
import com.tracker.deepvalue.domain.exception.BadRequestException;
import com.tracker.deepvalue.domain.model.AtivoDomain;
import com.tracker.deepvalue.domain.model.AtivoRendaFixaDomain;
import com.tracker.deepvalue.domain.model.AtivoVariavelDomain;

import java.util.Objects;

public class CadastraAtivoUseCaseImpl implements CadastraAtivoUseCase {

    private final CadastraAtivoRendaFixaUseCase cadastraAtivoRendaFixaUseCase;
    private final CadastraAtivoRendaVariavelUseCase cadastraAtivoRendaVariavelUseCase;
    private final CarteiraDomainService carteiraDomainService;

    public CadastraAtivoUseCaseImpl(CadastraAtivoRendaFixaUseCase cadastraAtivoRendaFixaUseCase,
                                    CadastraAtivoRendaVariavelUseCase cadastraAtivoRendaVariavelUseCase,
                                    CarteiraDomainService carteiraDomainService) {
        this.cadastraAtivoRendaFixaUseCase = cadastraAtivoRendaFixaUseCase;
        this.cadastraAtivoRendaVariavelUseCase = cadastraAtivoRendaVariavelUseCase;
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public AtivoDomain cadastraAtivo(AtivoDomain domain) {

        if(domain instanceof AtivoRendaFixaDomain rendaFixa){
            validaBase(domain);
            validaRendaFixa(rendaFixa);
            return cadastraAtivoRendaFixaUseCase.cadastraAtivoRendaFixa(rendaFixa);
        }

        if(domain instanceof AtivoVariavelDomain rendaVariavel){
            validaBase(domain);
            validaVariavel(rendaVariavel);
            return cadastraAtivoRendaVariavelUseCase.cadastraAtivoRendaVariavel(rendaVariavel);
        }
        throw new BadRequestException("Tipo de ativo invalido");
    }

    private void validaBase(AtivoDomain domain) {
        if (domain.getCarteiraDomain() == null || domain.getCarteiraDomain().getId() == null) {
            throw new BadRequestException("Carteira do ativo e obrigatoria");
        }
        if (Objects.isNull(domain.getNome()) || domain.getNome().isBlank()) {
            throw new BadRequestException("Nome do ativo e obrigatorio");
        }
        carteiraDomainService.getId(domain.getCarteiraDomain().getId());
    }

    private void validaRendaFixa(AtivoRendaFixaDomain domain) {
        if (domain.getTipoRendaFixaEnum() == null) {
            throw new BadRequestException("Tipo de renda fixa e obrigatorio");
        }
        if (domain.getIndexadorEnum() == null) {
            throw new BadRequestException("Indexador e obrigatorio para renda fixa");
        }
    }

    private void validaVariavel(AtivoVariavelDomain domain) {
        if (Objects.isNull(domain.getCodigo()) || domain.getCodigo().isBlank()) {
            throw new BadRequestException("Codigo e obrigatorio para ativo de renda variavel");
        }
        if (domain.getTipoVariavelEnum() == null) {
            throw new BadRequestException("Tipo de renda variavel e obrigatorio");
        }
    }
}
