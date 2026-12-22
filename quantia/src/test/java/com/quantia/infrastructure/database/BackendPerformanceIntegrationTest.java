package com.quantia.infrastructure.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.quantia.application.port.output.AiConversationPort;
import com.quantia.application.usecase.ativo.AtivoMercadoUseCase;
import com.quantia.application.usecase.carteira.CarteiraUsuarioUseCase;
import com.quantia.application.usecase.cotacao.CotacaoMercadoUseCase;
import com.quantia.domain.enums.TipoOperacaoEnum;
import com.quantia.domain.enums.TipoVariavelEnum;
import com.quantia.domain.exception.ResourceNotFoundException;
import com.quantia.domain.model.AtivoVariavelDomain;
import com.quantia.infrastructure.database.entities.AtivoMercadoEntity;
import com.quantia.infrastructure.database.repository.AtivoMercadoRepository;
import com.quantia.infrastructure.database.repository.CotacaoMercadoRepository;

import jakarta.persistence.EntityManager;

import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootTest(
        properties = {
            "spring.datasource.url=jdbc:h2:mem:backend-performance;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "spring.datasource.username=sa",
            "spring.datasource.password=",
            "spring.datasource.driver-class-name=org.h2.Driver",
            "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "telegram.enabled=false"
        })
@Transactional
class BackendPerformanceIntegrationTest {
    @MockitoBean private AiConversationPort ia;

    @Autowired private CarteiraUsuarioUseCase carteiras;

    @Autowired private AtivoMercadoUseCase ativos;

    @Autowired private CotacaoMercadoUseCase cotacoes;

    @Autowired private CotacaoMercadoRepository cotacaoRepository;

    @Autowired private EntityManager entityManager;

    @Autowired private AtivoMercadoRepository ativoRepository;

    private void cadastrar(String ticket) {
        var ativo = new AtivoVariavelDomain();
        ativo.setTicket(ticket);
        ativo.setNome(ticket);
        ativo.setTipo(TipoVariavelEnum.ACAO);
        ativos.cadastrar(ativo);
    }

    @Test
    void bancoRejeitaTickerDuplicadoMesmoForaDoCasoDeUso() {
        cadastrar("TEST3");
        var duplicado = new AtivoMercadoEntity();
        duplicado.setCodigo("TEST3");
        duplicado.setNome("Outro nome");
        duplicado.setTipoVariavelEnum(TipoVariavelEnum.ACAO);
        assertThrows(
                DataIntegrityViolationException.class,
                () -> ativoRepository.saveAndFlush(duplicado));
    }

    @Test
    void saldoAgregadoUsaDuasConsultasENaoCarregaHistorico() {
        cadastrar("TEST3");
        var carteira = carteiras.criar(1L, "Principal");
        var data = LocalDateTime.now().minusDays(10);
        for (int i = 0; i < 10; i++) {
            carteiras.registrarLancamento(1L, carteira.getId(), "TEST3", TipoOperacaoEnum.ENTRADA,
                    10, BigDecimal.TEN, data.plusHours(i));
        }
        carteiras.registrarLancamento(1L, carteira.getId(), "TEST3", TipoOperacaoEnum.SAIDA,
                3, BigDecimal.TEN, data.plusDays(1));
        entityManager.flush();
        entityManager.clear();

        var estatisticas = entityManager.getEntityManagerFactory()
                        .unwrap(SessionFactory.class)
                        .getStatistics();
        boolean habilitado = estatisticas.isStatisticsEnabled();
        estatisticas.setStatisticsEnabled(true);
        estatisticas.clear();
        try {
            var resumo = carteiras.consultarPosicoes(1L, carteira.getId());
            assertEquals(0, new BigDecimal("97").compareTo(resumo.posicoes().getFirst().quantidade()));
            assertTrue(estatisticas.getPrepareStatementCount() <= 2);
            assertEquals(0, estatisticas.getCollectionFetchCount());
            assertThrows(ResourceNotFoundException.class, () -> carteiras.consultarPosicoes(2L, carteira.getId()));
        } finally {
            estatisticas.setStatisticsEnabled(habilitado);
        }
    }

    @Test
    void historicoPaginadoPreservaOrdemEIsolamento() {
        cadastrar("TEST3");
        var carteira = carteiras.criar(1L, "Principal");
        var data = LocalDateTime.now().minusDays(10);
        for (int i = 1; i <= 5; i++) {
            carteiras.registrarLancamento(1L, carteira.getId(), "TEST3",
                    TipoOperacaoEnum.ENTRADA, i, BigDecimal.TEN,
                    data.plusHours(i));
        }
        var pagina = carteiras.listarLancamentos(1L, carteira.getId(), "TEST3", 1, 2);
        assertEquals(2, pagina.size());
        assertEquals(3, pagina.getFirst().getQuantidade());
        assertEquals(2, pagina.getLast().getQuantidade());
        assertThrows(ResourceNotFoundException.class, () -> carteiras.listarLancamentos(2L, carteira.getId(), "TEST3", 0, 2));
    }

    @Test
    void listagemCompletaBuscaCarteirasEmLote() {
        cadastrar("TEST3");
        for (int i = 0; i < 4; i++) {
            var carteira = carteiras.criar(1L, "Carteira " + i);
            carteiras.registrarLancamento(1L, carteira.getId(), "TEST3",
                    TipoOperacaoEnum.ENTRADA, 1, BigDecimal.TEN,
                    LocalDateTime.now());
        }
        entityManager.flush();
        entityManager.clear();
        var estatisticas =
                entityManager.getEntityManagerFactory()
                        .unwrap(SessionFactory.class)
                        .getStatistics();
        boolean habilitado = estatisticas.isStatisticsEnabled();
        estatisticas.setStatisticsEnabled(true);
        estatisticas.clear();
        try {
            assertEquals(4, carteiras.listar(1L).size());
            assertTrue(estatisticas.getPrepareStatementCount() <= 3,
                    "Consultas SQL: " + estatisticas.getPrepareStatementCount());
        } finally {
            estatisticas.setStatisticsEnabled(habilitado);
        }
    }

    @Test
    void retencaoPreservaUltimaCotacaoMesmoAntiga() {
        cadastrar("TEST3");
        cadastrar("TEST4");
        var data = LocalDateTime.now().minusDays(60);
        var antiga = cotacoes.registrar("TEST3", BigDecimal.ONE, data, "teste");
        var ultima = cotacoes.registrar("TEST3", BigDecimal.TEN, data.plusDays(1), "teste");
        var unica = cotacoes.registrar("TEST4", BigDecimal.ONE, data, "teste");
        new RetencaoCotacoes(cotacaoRepository, 30).limpar();
        entityManager.flush();
        entityManager.clear();
        assertFalse(cotacaoRepository.existsById(antiga.getId()));
        assertTrue(cotacaoRepository.existsById(ultima.getId()));
        assertTrue(cotacaoRepository.existsById(unica.getId()));
    }
}
