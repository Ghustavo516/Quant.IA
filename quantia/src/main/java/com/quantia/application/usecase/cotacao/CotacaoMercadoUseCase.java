package com.quantia.application.usecase.cotacao;

import com.quantia.domain.model.CotacaoDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CotacaoMercadoUseCase {

    CotacaoDomain consultarCotacao(String ticket);

    CotacaoDomain consultarUltima(String ticket);

    CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte);
    CotacaoDomain registrarComMoeda(String ticket, BigDecimal preco, LocalDateTime data, String fonte, String moeda);
}
