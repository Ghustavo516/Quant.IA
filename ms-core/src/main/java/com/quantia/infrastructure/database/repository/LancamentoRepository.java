package com.quantia.infrastructure.database.repository;

import com.quantia.infrastructure.database.entities.LancamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LancamentoRepository extends JpaRepository<LancamentoEntity, Long> {

    @Query("select l from LancamentoEntity l where l.carteira.id = :idCarteira")
    List<LancamentoEntity> buscarPorCarteira(@Param("idCarteira") Long idCarteira);

    @Query("select case when count(l) > 0 then true else false end from LancamentoEntity l "
            + "where l.id = :idLancamento and l.carteira.idUsuario = :idUsuario")
    boolean pertenceAoUsuario(@Param("idLancamento") Long idLancamento,
                              @Param("idUsuario") Long idUsuario);
}
