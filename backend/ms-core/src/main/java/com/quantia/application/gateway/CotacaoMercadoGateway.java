package com.quantia.application.gateway;

import com.quantia.domain.model.Cotacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface CotacaoMercadoGateway {

    Optional<Cotacao> consultarUltima(String ticket);
    Cotacao registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte);
}
