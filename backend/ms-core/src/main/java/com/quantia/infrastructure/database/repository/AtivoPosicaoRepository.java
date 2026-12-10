package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.AtivoPosicaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

public interface AtivoPosicaoRepository extends JpaRepository<AtivoPosicaoEntity, Long> {

    Optional<AtivoPosicaoEntity> findByCarteiraIdAndAtivoMercadoId(Long carteiraId, Long ativoId);

    @EntityGraph(attributePaths = "ativoMercado")
    List<AtivoPosicaoEntity> findByCarteiraId(Long carteiraId);
}
