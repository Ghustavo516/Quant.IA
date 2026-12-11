package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.CotacaoMercadoEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CotacaoMercadoRepository extends JpaRepository<CotacaoMercadoEntity, Long> {

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdOrderByDataDescIdDesc(Long ativoId);

    @Query("""
            select c.id from CotacaoMercadoEntity c where c.data < :limite
            and exists (select n.id from CotacaoMercadoEntity n where n.ativo.id = c.ativo.id
                and (n.data > c.data or (n.data = c.data and n.id > c.id))) order by c.id
            """)
    List<Long> buscarHistoricoExpirado(@Param("limite")
                                       LocalDateTime limite, Pageable pagina);

    Optional<CotacaoMercadoEntity> findFirstByAtivoCodigoIgnoreCaseOrderByDataDescIdDesc(String codigo);

    Optional<CotacaoMercadoEntity> findFirstByAtivoIdAndDataAndFonteAndPreco(
            Long ativoId, LocalDateTime data, String fonte, BigDecimal preco);
}
