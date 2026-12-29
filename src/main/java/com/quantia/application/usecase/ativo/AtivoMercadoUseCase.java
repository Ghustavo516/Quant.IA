package com.quantia.application.usecase.ativo;

import com.quantia.domain.model.AtivoVariavelDomain;

import java.util.List;

public interface AtivoMercadoUseCase {

    List<AtivoVariavelDomain> listar();

    AtivoVariavelDomain buscar(String ticket);

    AtivoVariavelDomain cadastrar(AtivoVariavelDomain ativo);
}
