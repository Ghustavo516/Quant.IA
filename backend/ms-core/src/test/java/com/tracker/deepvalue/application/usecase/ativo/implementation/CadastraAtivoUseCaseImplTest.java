package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.implementation.CadastraAtivoUseCaseImpl;
import com.quantia.application.usecase.ativoRendaFixa.CadastraAtivoRendaFixaUseCase;
import com.quantia.application.usecase.ativoRendaVariavel.CadastraAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.enums.IndexadorEnum;
import com.quantia.domain.enums.TipoRendaFixaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CadastraAtivoUseCaseImplTest {

    private final CadastraRendaFixaFake cadastraRendaFixaUseCase = new CadastraRendaFixaFake();
    private final CadastraRendaVariavelFake cadastraRendaVariavelUseCase = new CadastraRendaVariavelFake();
    private final CarteiraFake carteiraDomainService = new CarteiraFake();
    private final CadastraAtivoUseCaseImpl useCase = new CadastraAtivoUseCaseImpl(
            cadastraRendaFixaUseCase,
            cadastraRendaVariavelUseCase,
            carteiraDomainService
    );

    @Test
    void cadastraAtivoVariavelValido() {
        AtivoVariavelDomain domain = ativoVariavelValido();

        assertSame(domain, useCase.cadastraAtivo(domain));
        assertSame(domain, cadastraRendaVariavelUseCase.domainSalvo);
    }

    @Test
    void rejeitaAtivoVariavelSemCodigo() {
        AtivoVariavelDomain domain = ativoVariavelValido();
        domain.setCodigo(" ");

        assertThrows(BadRequestException.class, () -> useCase.cadastraAtivo(domain));
    }

    @Test
    void cadastraAtivoRendaFixaValido() {
        AtivoRendaFixaDomain domain = ativoRendaFixaValido();

        assertSame(domain, useCase.cadastraAtivo(domain));
        assertSame(domain, cadastraRendaFixaUseCase.domainSalvo);
    }

    @Test
    void rejeitaAtivoRendaFixaSemIndexador() {
        AtivoRendaFixaDomain domain = ativoRendaFixaValido();
        domain.setIndexadorEnum(null);

        assertThrows(BadRequestException.class, () -> useCase.cadastraAtivo(domain));
    }

    private AtivoVariavelDomain ativoVariavelValido() {
        AtivoVariavelDomain domain = new AtivoVariavelDomain();
        domain.setNome("Petrobras");
        domain.setCodigo("PETR4");
        domain.setTipoVariavelEnum(TipoVariavelEnum.ACAO);
        domain.setCarteiraDomain(carteira());
        return domain;
    }

    private AtivoRendaFixaDomain ativoRendaFixaValido() {
        AtivoRendaFixaDomain domain = new AtivoRendaFixaDomain();
        domain.setNome("Tesouro IPCA");
        domain.setTipoRendaFixaEnum(TipoRendaFixaEnum.TESOURO);
        domain.setIndexadorEnum(IndexadorEnum.IPCA);
        domain.setCarteiraDomain(carteira());
        return domain;
    }

    private CarteiraDomain carteira() {
        CarteiraDomain carteira = new CarteiraDomain();
        carteira.setId(1L);
        return carteira;
    }

    private static class CadastraRendaFixaFake implements CadastraAtivoRendaFixaUseCase {
        private AtivoRendaFixaDomain domainSalvo;

        @Override
        public AtivoRendaFixaDomain cadastraAtivoRendaFixa(AtivoRendaFixaDomain domain) {
            domainSalvo = domain;
            return domain;
        }
    }

    private static class CadastraRendaVariavelFake implements CadastraAtivoRendaVariavelUseCase {
        private AtivoVariavelDomain domainSalvo;

        @Override
        public AtivoVariavelDomain cadastraAtivoRendaVariavel(AtivoVariavelDomain domain) {
            domainSalvo = domain;
            return domain;
        }
    }

    private static class CarteiraFake implements CarteiraDomainService {
        @Override
        public CarteiraDomain getId(Long id) {
            CarteiraDomain carteira = new CarteiraDomain();
            carteira.setId(id);
            return carteira;
        }

        @Override
        public List<CarteiraDomain> getAll() {
            return List.of();
        }

        @Override
        public List<CarteiraDomain> getAllByUsuarioId(Long idUsuario) {
            return List.of();
        }

        @Override
        public List<CarteiraDomain> getAllByTelegramUserId(Long telegramUserId) {
            return List.of();
        }

        @Override
        public List<CarteiraDomain> getByNome(String nome, Long userId) {
            return List.of();
        }

        @Override
        public List<CarteiraDomain> getByNomeAndTelegramUserId(String nome, Long telegramUserId) {
            return List.of();
        }

        @Override
        public CarteiraDomain save(CarteiraDomain domain) {
            return domain;
        }

        @Override
        public void delete(CarteiraDomain domain) {
        }
    }
}
