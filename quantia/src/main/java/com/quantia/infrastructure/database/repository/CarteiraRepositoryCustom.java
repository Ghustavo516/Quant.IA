package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CarteiraEntity;

import java.util.List;
import java.util.Optional;

public interface CarteiraRepositoryCustom {

    Optional<CarteiraEntity> buscarParaAlteracao(Long id, Long usuarioId);

    List<CarteiraEntity> buscarPorUsuario(Long idUsuario);
}
