package com.quantia.application.usecase.lancamento.implementation;

import com.quantia.application.usecase.lancamento.CadastraLancamentoUseCase;
import com.quantia.application.usecase.lancamentoRendaFixa.CadastraLancamentoRendaFixaUseCase;
import com.quantia.application.usecase.lancamentoRendaVariavel.CadastraLancamentoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import com.quantia.domain.model.LancamentoDomain;
import com.quantia.domain.model.LancamentoRendaFixaDomain;
import com.quantia.domain.model.LancamentoVariavelDomain;

import java.util.Objects;

public class CadastraLancamentoUseCaseImpl implements CadastraLancamentoUseCase {

    private final CadastraLancamentoRendaFixaUseCase cadastraLancamentoRendaFixaUseCase;
    private final CadastraLancamentoRendaVariavelUseCase cadastraLancamentoRendaVariavelUseCase;
    private final CarteiraDomainService carteiraDomainService;
    private final AtivoDomainService ativoDomainService;

    public CadastraLancamentoUseCaseImpl(CadastraLancamentoRendaFixaUseCase cadastraLancamentoRendaFixaUseCase,
                                         CadastraLancamentoRendaVariavelUseCase cadastraLancamentoRendaVariavelUseCase,
                                         CarteiraDomainService carteiraDomainService,
                                         AtivoDomainService ativoDomainService) {
        this.cadastraLancamentoRendaFixaUseCase = cadastraLancamentoRendaFixaUseCase;
        this.cadastraLancamentoRendaVariavelUseCase = cadastraLancamentoRendaVariavelUseCase;
        this.carteiraDomainService = carteiraDomainService;
        this.ativoDomainService = ativoDomainService;
    }

    @Override
    public LancamentoDomain cadastra(Long idCarteira, LancamentoDomain domain) {

        if(idCarteira == null){
            throw new BadRequestException("É necessario informar uma carteira para prosseguir com cadastro de um lançamento");
        }

        CarteiraDomain carteira = carteiraDomainService.getId(idCarteira);
        AtivoDomain ativo = carregaAtivoDaCarteira(domain, carteira);
        domain.setCarteiraDomain(carteira);
        domain.setAtivoDomain(ativo);

        if (domain instanceof LancamentoRendaFixaDomain rendaFixa) {
            if (!(ativo instanceof AtivoRendaFixaDomain)) {
                throw new BadRequestException("Lançamento de renda fixa exige um ativo de renda fixa");
            }
            return cadastraLancamentoRendaFixaUseCase.cadastraLancamentoRendaFixa(idCarteira, rendaFixa);
        }

        if (domain instanceof LancamentoVariavelDomain rendaVariavel) {
            if (!(ativo instanceof AtivoVariavelDomain)) {
                throw new BadRequestException("Lançamento de renda variável exige um ativo de renda variável");
            }
            return cadastraLancamentoRendaVariavelUseCase.cadastraLancamentoRendaVariavel(idCarteira, rendaVariavel);
        }
        throw new BadRequestException("Tipo de lançamento inválido");
    }

    private AtivoDomain carregaAtivoDaCarteira(LancamentoDomain domain, CarteiraDomain carteira) {
        if (domain.getAtivoDomain() == null || domain.getAtivoDomain().getId() == null) {
            throw new BadRequestException("Informe um ativo para cadastrar o lançamento");
        }

        AtivoDomain ativo = ativoDomainService.getId(domain.getAtivoDomain().getId());
        if (ativo.getCarteiraDomain() == null
                || !Objects.equals(carteira.getId(), ativo.getCarteiraDomain().getId())) {
            throw new BadRequestException("O ativo informado não pertence à carteira");
        }
        return ativo;
    }
}
