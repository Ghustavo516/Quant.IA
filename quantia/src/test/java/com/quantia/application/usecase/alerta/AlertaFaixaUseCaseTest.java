package com.quantia.application.usecase.alerta;

import com.quantia.application.gateway.AlertaUsuarioGateway;
import com.quantia.application.usecase.alerta.implementation.AlertaUsuarioUseCaseImpl;
import com.quantia.domain.enums.TipoCondicaoAlertaEnum;
import com.quantia.domain.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlertaFaixaUseCaseTest {
    private final AlertaUsuarioGateway gateway = mock(AlertaUsuarioGateway.class);
    private final AlertaUsuarioUseCase useCase = new AlertaUsuarioUseCaseImpl(gateway);

    @Test
    void faixaNormalizaTickerEMoeda() {
        useCase.criar(1L, " googl ", TipoCondicaoAlertaEnum.ENTRE, new BigDecimal("30"), new BigDecimal("40"), "usd");
        verify(gateway).criar(1L, "GOOGL", TipoCondicaoAlertaEnum.ENTRE, new BigDecimal("30"), new BigDecimal("40"), "USD");
    }

    @ParameterizedTest
    @CsvSource({"30,29", "30,-1", "30,0", "30,40.00001"})
    void faixaInvalidaNaoPersiste(String minimo, String maximo) {
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE,
            new BigDecimal(minimo), new BigDecimal(maximo), null));
        verifyNoInteractions(gateway);
    }

    @Test
    void exigeMaximoNaFaixaEMoedaNoExterior() {
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE,
            BigDecimal.TEN, null, "BRL"));
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "GOOGL", TipoCondicaoAlertaEnum.IGUAL, BigDecimal.TEN));
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.IGUAL,
            BigDecimal.TEN, BigDecimal.TEN, "BRL"));
        assertThrows(BadRequestException.class, () -> useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.IGUAL,
            BigDecimal.TEN, null, "XXX-INVALIDA"));
        verifyNoInteractions(gateway);
    }

    @Test
    void faixaDeUmValorEUsuarioValido() {
        useCase.criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE, BigDecimal.TEN, BigDecimal.TEN, null);
        verify(gateway).criar(1L, "TOTS3", TipoCondicaoAlertaEnum.ENTRE, BigDecimal.TEN, BigDecimal.TEN, "BRL");
        assertThrows(BadRequestException.class, () -> useCase.criar(null, "TOTS3", TipoCondicaoAlertaEnum.IGUAL, BigDecimal.TEN));
    }
}
