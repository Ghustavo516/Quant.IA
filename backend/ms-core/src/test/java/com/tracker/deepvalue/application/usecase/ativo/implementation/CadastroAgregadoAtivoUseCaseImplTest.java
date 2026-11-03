package com.tracker.deepvalue.application.usecase.ativo.implementation;

import com.quantia.application.usecase.cotacao.implementation.CadastraCotacaoUseCaseImpl;
import com.quantia.application.usecase.eventoCorporativo.implementation.CadastroEventoCorporativoUseCaseImpl;
import com.quantia.application.usecase.evolucaoRendaFixa.implementation.CadastraEvolucaoRendaFixaUseCaseImpl;
import com.quantia.domain.domainService.AtivoDomainService;
import com.quantia.domain.domainService.CotacaoDomainService;
import com.quantia.domain.domainService.EventoCorporativoDomainService;
import com.quantia.domain.domainService.EvolucaoRendaFixaService;
import com.quantia.domain.exception.BadRequestException;
import com.quantia.domain.model.AtivoDomain;
import com.quantia.domain.model.AtivoRendaFixaDomain;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.domain.model.CotacaoDomain;
import com.quantia.domain.model.EventoCorporativoDomain;
import com.quantia.domain.model.EvolucaoRendaFixaDomain;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CadastroAgregadoAtivoUseCaseImplTest {

    private final AtivoFake ativoDomainService = new AtivoFake();

    @Test
    void cotacaoAceitaApenasAtivoVariavel() {
        CotacaoFake cotacaoDomainService = new CotacaoFake();
        CadastraCotacaoUseCaseImpl useCase = new CadastraCotacaoUseCaseImpl(cotacaoDomainService, ativoDomainService);
        CotacaoDomain cotacao = cotacao();
        ativoDomainService.ativoAtual = new AtivoVariavelDomain();

        useCase.cadastraCotacao(1L, cotacao);

        assertSame(cotacao, cotacaoDomainService.domainSalvo);
    }

    @Test
    void cotacaoRejeitaAtivoRendaFixa() {
        CadastraCotacaoUseCaseImpl useCase = new CadastraCotacaoUseCaseImpl(new CotacaoFake(), ativoDomainService);
        ativoDomainService.ativoAtual = new AtivoRendaFixaDomain();

        assertThrows(BadRequestException.class, () -> useCase.cadastraCotacao(1L, cotacao()));
    }

    @Test
    void eventoCorporativoRejeitaAtivoRendaFixa() {
        CadastroEventoCorporativoUseCaseImpl useCase = new CadastroEventoCorporativoUseCaseImpl(new EventoFake(), ativoDomainService);
        EventoCorporativoDomain evento = eventoCorporativo();
        ativoDomainService.ativoAtual = new AtivoRendaFixaDomain();

        assertThrows(BadRequestException.class, () -> useCase.cadastraEventoCorporativo(1L, evento));
    }

    @Test
    void evolucaoRendaFixaRejeitaAtivoVariavel() {
        CadastraEvolucaoRendaFixaUseCaseImpl useCase = new CadastraEvolucaoRendaFixaUseCaseImpl(new EvolucaoFake(), ativoDomainService);
        EvolucaoRendaFixaDomain evolucao = evolucaoRendaFixa();
        ativoDomainService.ativoAtual = new AtivoVariavelDomain();

        assertThrows(BadRequestException.class, () -> useCase.cadastraEvolucaoRendaFixa(1L, evolucao));
    }

    private CotacaoDomain cotacao() {
        CotacaoDomain cotacao = new CotacaoDomain();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(1L);
        cotacao.setAtivoVariavelDomain(ativo);
        return cotacao;
    }

    private EventoCorporativoDomain eventoCorporativo() {
        EventoCorporativoDomain evento = new EventoCorporativoDomain();
        AtivoVariavelDomain ativo = new AtivoVariavelDomain();
        ativo.setId(1L);
        evento.setAtivoVariavelDomain(ativo);
        return evento;
    }

    private EvolucaoRendaFixaDomain evolucaoRendaFixa() {
        EvolucaoRendaFixaDomain evolucao = new EvolucaoRendaFixaDomain();
        AtivoRendaFixaDomain ativo = new AtivoRendaFixaDomain();
        ativo.setId(1L);
        evolucao.setAtivoRendaFixaDomain(ativo);
        return evolucao;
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

    private static class CotacaoFake implements CotacaoDomainService {
        private CotacaoDomain domainSalvo;

        @Override
        public CotacaoDomain getId(Long id) {
            return null;
        }

        @Override
        public List<CotacaoDomain> getAllByAtivoId(Long idAtivo) {
            return List.of();
        }

        @Override
        public CotacaoDomain save(CotacaoDomain domain) {
            domainSalvo = domain;
            return domain;
        }

        @Override
        public void delete(CotacaoDomain domain) {
        }
    }

    private static class EventoFake implements EventoCorporativoDomainService {
        @Override
        public EventoCorporativoDomain getId(Long id) {
            return null;
        }

        @Override
        public List<EventoCorporativoDomain> getAllByAtivoId(Long idAtivo) {
            return List.of();
        }

        @Override
        public EventoCorporativoDomain saveOrUpdate(EventoCorporativoDomain domain) {
            return domain;
        }

        @Override
        public void deleta(EventoCorporativoDomain domain) {
        }
    }

    private static class EvolucaoFake implements EvolucaoRendaFixaService {
        @Override
        public EvolucaoRendaFixaDomain getId(Long id) {
            return null;
        }

        @Override
        public List<EvolucaoRendaFixaDomain> getAllByAtivoId(Long idAtivo) {
            return List.of();
        }

        @Override
        public EvolucaoRendaFixaDomain saveOrUpdate(EvolucaoRendaFixaDomain domain) {
            return domain;
        }

        @Override
        public void delete(EvolucaoRendaFixaDomain domain) {
        }
    }
}
