package com.quantia.application.gateway;

import com.quantia.domain.model.AtivoDomain;

import java.util.List;
import java.util.Optional;

public interface AtivoGateway {

    Optional<AtivoDomain> getAtivoById(Long idAtivo);

    List<AtivoDomain> getAllAtivos();

    List<AtivoDomain> getAllAtivosByUsuarioId(Long idUsuario);

    AtivoDomain saveOrUpdateAtivo(AtivoDomain ativoDomain);

    void deleteAtivo(AtivoDomain ativoDomain);
}
