package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AtivoPosicaoRepository
        extends JpaRepository<AtivoPosicaoEntity, Long>, AtivoPosicaoRepositoryCustom {

    Optional<AtivoPosicaoEntity> findByCarteiraIdAndAtivoMercadoId(Long carteiraId, Long ativoId);

    @EntityGraph(attributePaths = "ativoMercado")
    List<AtivoPosicaoEntity> findByCarteiraIdIn(List<Long> carteiraIds);

    @EntityGraph(attributePaths = "ativoMercado")
    List<AtivoPosicaoEntity> findByCarteiraId(Long carteiraId);
}
