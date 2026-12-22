package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface CotacaoMercadoRepository
        extends JpaRepository<CotacaoMercadoEntity, Long>, CotacaoMercadoRepositoryCustom {

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdOrderByDataDescIdDesc(Long ativoId);

    Optional<CotacaoMercadoEntity> findFirstByAtivoCodigoIgnoreCaseOrderByDataDescIdDesc(
            String codigo);

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdAndDataAndFonteAndPreco(
            Long ativoId, LocalDateTime data, String fonte, BigDecimal preco);
}
