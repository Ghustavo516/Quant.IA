package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.AtualizaLancamentoUseCase;
import com.quantia.application.usecase.lancamentoRendaFixa.AtualizaLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.AtualizaLancamentoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.LancamentoDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.domain.model.LancamentoRendaFixaDomain;
import com.quantia.domain.model.LancamentoVariavelDomain;

import java.util.Objects;

public class AtualizaLancamentoUseCaseImpl implements AtualizaLancamentoUseCase {

    private final AtualizaLancamentoRendaFixaUseCase atualizaLancamentoRendaFixaUseCase;
    private final AtualizaLancamentoRendaVariavelUseCase atualizaLancamentoRendaVariavelUseCase;
    private final LancamentoDomainService lancamentoDomainService;
    private final AtivoDomainService ativoDomainService;

    public AtualizaLancamentoUseCaseImpl(AtualizaLancamentoRendaFixaUseCase atualizaLancamentoRendaFixaUseCase,
                                         AtualizaLancamentoRendaVariavelUseCase atualizaLancamentoRendaVariavelUseCase,
                                         LancamentoDomainService lancamentoDomainService,
                                         AtivoDomainService ativoDomainService) {
        this.atualizaLancamentoRendaFixaUseCase = atualizaLancamentoRendaFixaUseCase;
        this.atualizaLancamentoRendaVariavelUseCase = atualizaLancamentoRendaVariavelUseCase;
        this.lancamentoDomainService = lancamentoDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public LancamentoDomain atualiza(Long idLancamento, LancamentoDomain domain) {

        if(idLancamento == null){
            throw new BadRequestException("Informe um lancamento para prosseguir com a alteração do lançamento");
        }

        LancamentoDomain atual = lancamentoDomainService.getId(idLancamento);
        validaTipoDoLancamento(atual, domain);

        AtivoDomain ativo = carregaAtivoDaCarteira(domain, atual);
        domain.setId(idLancamento);
        domain.setCarteiraDomain(atual.getCarteiraDomain());
        domain.setAtivoDomain(ativo);

        if (domain instanceof LancamentoRendaFixaDomain rendaFixa) {
            if (!(ativo instanceof AtivoRendaFixaDomain)) {
                throw new BadRequestException("Lançamento de renda fixa exige um ativo de renda fixa");
            }
            return atualizaLancamentoRendaFixaUseCase.atualizaLancamentoRendaFixa(idLancamento, rendaFixa);
        }

        if (domain instanceof LancamentoVariavelDomain rendaVariavel) {
            if (!(ativo instanceof AtivoVariavelDomain)) {
                throw new BadRequestException("Lançamento de renda variável exige um ativo de renda variável");
            }
            return atualizaLancamentoRendaVariavelUseCase.atualizaLancamentoRendaVariavel(idLancamento, rendaVariavel);
        }
        throw new BadRequestException("Tipo de lançamento inválido");
    }

    private void validaTipoDoLancamento(LancamentoDomain atual, LancamentoDomain alteracao) {
        boolean ambosRendaFixa = atual instanceof LancamentoRendaFixaDomain
                && alteracao instanceof LancamentoRendaFixaDomain;
        boolean ambosRendaVariavel = atual instanceof LancamentoVariavelDomain
                && alteracao instanceof LancamentoVariavelDomain;
        if (!ambosRendaFixa && !ambosRendaVariavel) {
            throw new BadRequestException("Não é permitido alterar o tipo do lançamento");
        }
    }

    private AtivoDomain carregaAtivoDaCarteira(LancamentoDomain alteracao, LancamentoDomain atual) {
        if (alteracao.getAtivoDomain() == null || alteracao.getAtivoDomain().getId() == null) {
            throw new BadRequestException("Informe um ativo para atualizar o lançamento");
        }
        if (atual.getCarteiraDomain() == null || atual.getCarteiraDomain().getId() == null) {
            throw new BadRequestException("O lançamento não possui uma carteira válida");
        }

        AtivoDomain ativo = ativoDomainService.getId(alteracao.getAtivoDomain().getId());
        if (ativo.getCarteiraDomain() == null
                || !Objects.equals(atual.getCarteiraDomain().getId(), ativo.getCarteiraDomain().getId())) {
            throw new BadRequestException("O ativo informado não pertence à carteira do lançamento");
        }
        return ativo;
    }
}
