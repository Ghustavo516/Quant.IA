package com.quantia.infrastructure.database.repository;

import com.quantia.domain.model.PosicaoSaldoDomain;

import java.util.List;

public interface AtivoPosicaoRepositoryCustom {

    List<PosicaoSaldoDomain> consultarSaldos(Long usuarioId, Long carteiraId);
}
