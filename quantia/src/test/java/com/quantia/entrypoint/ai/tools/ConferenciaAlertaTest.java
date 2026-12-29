package com.quantia.entrypoint.ai.tools;

import com.quantia.application.model.EstadoConversa;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class ConferenciaAlertaTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "Crie alerta TOTS3 mais de R$ 31,41|MAIOR|31.41",
        "Avise TOTS3 menos de R$ 30|MENOR|30",
        "Crie alerta TOTS3 no máximo R$ 30|MENOR_IGUAL|30",
        "Crie alerta TOTS3 no mínimo R$ 30|MAIOR_IGUAL|30",
        "Crie alerta TOTS3 maior ou igual a R$ 30|MAIOR_IGUAL|30",
        "Crie alerta TOTS3 exatamente R$ 1.000,50|IGUAL|1000.50",
        "Crie alerta TOTS3 atingir R$ 1.000|IGUAL|1000",
        "Crie um alerta para TOTS3 quando o preço for exatamente R$ 31,41.|IGUAL|31.41",
        "Crie um alerta para TOTS3 quando o preço for menos de R$ 31,41.|MENOR|31.41",
        "Crie um alerta para TOTS3 quando o preço for mais de R$ 31,41.|MAIOR|31.41",
        "Crie um alerta para TOTS3 quando o preço for no máximo R$ 31,41.|MENOR_IGUAL|31.41",
        "Crie um alerta para TOTS3 quando o preço for no mínimo R$ 31,41.|MAIOR_IGUAL|31.41"})
    void preservaCondicoesEValores(String original, TipoCondicaoAlertaEnum condicao, String preco) {
        assertNull(ConferenciaAlerta.validar(original, null, "TOTS3", condicao, new BigDecimal(preco), null, "BRL"));
    }

    @Test
    void preservaPapeisDaFaixaSemInverterOuCompletarLimites() {
        assertNull(ConferenciaAlerta.validar("Crie um alerta de preço para TOTS3 quando estiver entre R$ 30 e R$ 40, incluindo os limites.", null, "TOTS3", TipoCondicaoAlertaEnum.ENTRE,
            new BigDecimal("30"), new BigDecimal("40"), "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta TOTS3 mínimo R$ 40 máximo R$ 30", null, "TOTS3", TipoCondicaoAlertaEnum.ENTRE,
            new BigDecimal("30"), new BigDecimal("40"), "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta TOTS3 mínimo R$ 30, ainda não informei máximo", null, "TOTS3", TipoCondicaoAlertaEnum.ENTRE,
            new BigDecimal("30"), new BigDecimal("40"), "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie um alerta de preço para TOTS3 quando estiver entre R$ 30 e R$ 40, incluindo os limites.", null, "TOTS3", TipoCondicaoAlertaEnum.MAIOR,
            new BigDecimal("30"), null, "BRL"));
    }

    @Test
    void rejeitaNumerosDeQuantidadeComoPrecoComparadorAlteradoETickerInventado() {
        assertNotNull(ConferenciaAlerta.validar("Crie alerta TOTS3 acima do preço de compra de 30 ações", null, "TOTS3",
            TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"), null, "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta TOTS3 mais de 30", null, "TOTS3",
            TipoCondicaoAlertaEnum.MAIOR_IGUAL, new BigDecimal("30"), null, "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta TOTS3 mais de 30", null, "TOTV3",
            TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"), null, "BRL"));
    }

    @Test
    void exigeMoedaEstrangeiraExplicitaERejeitaTrocaDeUsdParaBrl() {
        assertNull(ConferenciaAlerta.validar("Crie alerta GOOGL exatamente 200 dólares americanos moeda USD", null, "GOOGL",
            TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "USD"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta GOOGL exatamente 200", null, "GOOGL",
            TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "USD"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta GOOGL exatamente 200 USD", null, "GOOGL",
            TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "BRL"));
        assertNotNull(ConferenciaAlerta.validar("Crie alerta GOOGL exatamente 200", null, "GOOGL",
            TipoCondicaoAlertaEnum.IGUAL, new BigDecimal("200"), null, "BRL"));
    }

    @Test
    void tickerSelecionadoPodeSerReutilizadoMasNegacaoNaoAutoriza() {
        var estado = new EstadoConversa();
        estado.ticketMercado("TOTS3");
        assertNull(ConferenciaAlerta.validar("Crie um alerta para ela acima de R$ 30", estado, "TOTS3",
            TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"), null, null));
        assertNotNull(ConferenciaAlerta.validar("Não crie um alerta TOTS3 acima de R$ 30", estado, "TOTS3",
            TipoCondicaoAlertaEnum.MAIOR, new BigDecimal("30"), null, null));
    }
}
