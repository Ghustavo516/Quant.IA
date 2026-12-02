package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CotacaoMercadoRepository extends JpaRepository<CotacaoMercadoEntity, Long> {

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdOrderByDataDescIdDesc(Long ativoId);

    Optional<CotacaoMercadoEntity> findFirstByAtivoCodigoIgnoreCaseOrderByDataDescIdDesc(String codigo);

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdAndDataAndFonteAndPreco(
            Long ativoId, java.time.LocalDateTime data, String fonte, java.math.BigDecimal preco);
}
