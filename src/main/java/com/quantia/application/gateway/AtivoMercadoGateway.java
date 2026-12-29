package com.quantia.application.gateway;

import com.quantia.domain.model.AtivoVariavelDomain;

import java.util.List;
import java.util.Optional;

public interface AtivoMercadoGateway {

    List<AtivoVariavelDomain> listar();

    Optional<AtivoVariavelDomain> buscarPorTicket(String ticket);

    AtivoVariavelDomain salvar(AtivoVariavelDomain ativo);
}
