package com.quantia.entrypoint.ai.tools;

import com.quantia.application.port.output.OperacoesIdempotentesPort;
import com.quantia.application.usecase.alerta.AlertaUsuarioUseCase;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import java.math.BigDecimal;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlertaProvenienciaToolsTest {
    private final AlertaUsuarioUseCase useCase = mock(AlertaUsuarioUseCase.class);
    private final OperacoesIdempotentesPort operacoes = mock(OperacoesIdempotentesPort.class);
    private final AlertaUsuarioTools ferramenta = new AlertaUsuarioTools(useCase, operacoes);

    @Test
    void limiteInventadoNaoChegaAoUseCaseOuRegistroDeOperacao() {
        var contexto = contexto("Crie um alerta TOTS3 por faixa, mínimo R$ 30. Ainda não informei máximo.");
        String resposta = ferramenta.criar("TOTS3", TipoCondicaoAlertaEnum.ENTRE, new BigDecimal("30"),
            new BigDecimal("50"), "BRL", contexto);
        assertTrue(resposta.contains("não informou"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void tickerComparadorOuMoedaInventadosNaoCriamAlerta() {
        ferramenta.criar("TOTV3", TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"), null, "BRL",
            contexto("Crie alerta TOTS3 mais de R$ 30"));
        ferramenta.criar("TOTS3", TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("30"), null, "BRL",
            contexto("Crie alerta TOTS3 mais de R$ 30"));
        ferramenta.criar("GOOGL", TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "USD",
            contexto("Crie alerta GOOGL exatamente 200"));
        ferramenta.criar("GOOGL", TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "BRL",
            contexto("Crie alerta GOOGL exatamente 200 USD"));
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void negacaoDiretaBloqueiaMesmoSeModeloEscolherFerramentaDeCriacao() {
        String resposta = ferramenta.criar("TOTS3", TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"),
            null, "BRL", contexto("Não crie alerta TOTS3 acima de R$ 30"));
        assertTrue(resposta.contains("Nenhum alerta foi criado"), resposta);
        verifyNoInteractions(useCase, operacoes);
    }

    @Test
    void idDeCancelamentoNaoPodeSerInventado() {
        assertTrue(ferramenta.cancelar(99L, contexto("Cancele meu alerta de ID 7")).contains("Informe o ID"));
        assertTrue(ferramenta.cancelar(7L, contexto("Cancele meu alerta")).contains("Informe o ID"));
        verifyNoInteractions(useCase, operacoes);
    }

    private ToolContext contexto(String mensagem) {
        return new ToolContext(Map.of("usuarioId", 1L, "mensagemOriginal", mensagem));
    }
}
