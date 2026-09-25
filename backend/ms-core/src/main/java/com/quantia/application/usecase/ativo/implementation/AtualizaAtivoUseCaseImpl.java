package com.quantia.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.AtualizaAtivoUseCase;
import com.quantia.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.quantia.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;

import java.util.Objects;

public class AtualizaAtivoUseCaseImpl implements AtualizaAtivoUseCase {

    private final AtualizaAtivoRendaFixaUseCase atualizaAtivoRendaFixaUseCase;
    private final AtualizaAtivoRendaVariavelUseCase atualizaAtivoRendaVariavelUseCase;
    private final AtivoDomainService ativoDomainService;
    private final CarteiraDomainService carteiraDomainService;

    public AtualizaAtivoUseCaseImpl(AtualizaAtivoRendaFixaUseCase atualizaAtivoRendaFixaUseCase,
                                    AtualizaAtivoRendaVariavelUseCase atualizaAtivoRendaVariavelUseCase,
                                    AtivoDomainService ativoDomainService,
                                    CarteiraDomainService carteiraDomainService) {
        this.atualizaAtivoRendaFixaUseCase = atualizaAtivoRendaFixaUseCase;
        this.atualizaAtivoRendaVariavelUseCase = atualizaAtivoRendaVariavelUseCase;
        this.ativoDomainService = ativoDomainService;
        this.carteiraDomainService = carteiraDomainService;
    }

    @Override
    public AtivoDomain atualiza(Long idAtivo, AtivoDomain domain) {

        if(idAtivo == null){
            throw new BadRequestException("Informe um ativo para prosseguir com a atualização");
        }

        AtivoDomain ativoAtual = ativoDomainService.getId(idAtivo);
        domain.setId(idAtivo);
        validaBase(domain);

        if(domain instanceof AtivoRendaFixaDomain rendaFixa){
            if (!(ativoAtual instanceof AtivoRendaFixaDomain)) {
                throw new BadRequestException("Nao e permitido alterar a categoria do ativo");
            }
            validaRendaFixa(rendaFixa);
            return atualizaAtivoRendaFixaUseCase.atualizaAtivoRendaFixa(rendaFixa);
        }
        if(domain instanceof AtivoVariavelDomain rendaVariavel){
            if (!(ativoAtual instanceof AtivoVariavelDomain)) {
                throw new BadRequestException("Nao e permitido alterar a categoria do ativo");
            }
            validaVariavel(rendaVariavel);
            return atualizaAtivoRendaVariavelUseCase.atualizaAtivoRendaVariavel(rendaVariavel);
        }
        throw new BadRequestException("Tipo de ativo invalido");
    }

    private void validaBase(AtivoDomain domain) {
        if (domain.getId() == null) {
            throw new BadRequestException("Id do ativo e obrigatorio");
        }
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
