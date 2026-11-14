package com.quantia.application.gateway;

import com.quantia.domain.model.AtivoVariavel;

import java.util.List;
import java.util.Optional;

public interface AtivoMercadoGateway {

    List<AtivoVariavel> listar();

    Optional<AtivoVariavel> buscarPorTicket(String ticket);

    AtivoVariavel salvar(AtivoVariavel ativo);
}
