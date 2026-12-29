package com.quantia.application.gateway;

import com.quantia.domain.model.CotacaoDomain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface CotacaoMercadoGateway {

    Optional<CotacaoDomain> consultarUltima(String ticket);

    Optional<CotacaoDomain> consultarUltimaPorAtivo(Long ativoId);

    CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte);
    CotacaoDomain registrar(String ticket, BigDecimal preco, LocalDateTime data, String fonte, String moeda);
}
