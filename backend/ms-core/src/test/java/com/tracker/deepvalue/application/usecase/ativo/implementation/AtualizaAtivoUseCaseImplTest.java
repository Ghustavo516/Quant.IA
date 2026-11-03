package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.quantia.application.usecase.ativo.implementation.AtualizaAtivoUseCaseImpl;
import com.quantia.application.usecase.ativoRendaFixa.AtualizaAtivoRendaFixaUseCase;
import com.quantia.application.usecase.ativoRendaVariavel.AtualizaAtivoRendaVariavelUseCase;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CarteiraDomainService;
import com.quantia.domain.enums.IndexadorEnum;
import com.quantia.domain.enums.TipoRendaFixaEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CarteiraDomain;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AtualizaAtivoUseCaseImplTest {

    private final AtualizaRendaFixaFake atualizaRendaFixaUseCase = new AtualizaRendaFixaFake();
    private final AtualizaRendaVariavelFake atualizaRendaVariavelUseCase = new AtualizaRendaVariavelFake();
    private final AtivoFake ativoDomainService = new AtivoFake();
    private final CarteiraFake carteiraDomainService = new CarteiraFake();
    private final AtualizaAtivoUseCaseImpl useCase = new AtualizaAtivoUseCaseImpl(
            atualizaRendaFixaUseCase,
            atualizaRendaVariavelUseCase,
            ativoDomainService,
            carteiraDomainService
    );

    @Test
    void atualizaAtivoVariavelExistente() {
        AtivoVariavelDomain domain = ativoVariavelValido();
        ativoDomainService.ativoAtual = new AtivoVariavelDomain();

        assertSame(domain, useCase.atualiza(10L, domain));
        assertSame(domain, atualizaRendaVariavelUseCase.domainSalvo);
    }

    @Test
    void rejeitaTrocaDeCategoriaNoUpdate() {
        AtivoRendaFixaDomain domain = ativoRendaFixaValido();
        ativoDomainService.ativoAtual = new AtivoVariavelDomain();

        assertThrows(BadRequestException.class, () -> useCase.atualiza(10L, domain));
    }

    @Test
    void rejeitaAtivoVariavelSemTipo() {
        AtivoVariavelDomain domain = ativoVariavelValido();
        domain.setTipoVariavelEnum(null);
        ativoDomainService.ativoAtual = new AtivoVariavelDomain();

        assertThrows(BadRequestException.class, () -> useCase.atualiza(10L, domain));
    }

    private AtivoVariavelDomain ativoVariavelValido() {
        AtivoVariavelDomain domain = new AtivoVariavelDomain();
        domain.setId(10L);
        domain.setNome("Petrobras");
        domain.setCodigo("PETR4");
        domain.setTipoVariavelEnum(TipoVariavelEnum.ACAO);
        domain.setCarteiraDomain(carteira());
        return domain;
    }

    private AtivoRendaFixaDomain ativoRendaFixaValido() {
        AtivoRendaFixaDomain domain = new AtivoRendaFixaDomain();
        domain.setId(10L);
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

    private static class AtualizaRendaFixaFake implements AtualizaAtivoRendaFixaUseCase {
        private AtivoRendaFixaDomain domainSalvo;

        @Override
        public AtivoRendaFixaDomain atualizaAtivoRendaFixa(AtivoRendaFixaDomain domain) {
            domainSalvo = domain;
            return domain;
        }
    }

    private static class AtualizaRendaVariavelFake implements AtualizaAtivoRendaVariavelUseCase {
        private AtivoVariavelDomain domainSalvo;

        @Override
        public AtivoVariavelDomain atualizaAtivoRendaVariavel(AtivoVariavelDomain domain) {
            domainSalvo = domain;
            return domain;
        }
    }

    private static class AtivoFake implements AtivoDomainService {
        private AtivoDomain ativoAtual;

        @Override
        public AtivoDomain getId(Long id) {
            return ativoAtual;
        }

        @Override
        public List<AtivoDomain> getAll() {
            return List.of();
        }

        @Override
        public List<AtivoDomain> getAllByUsuarioId(Long idUsuario) {
            return List.of();
        }

        @Override
        public void delete(AtivoDomain domain) {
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
